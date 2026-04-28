package com.boot.config;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import com.boot.entity.Admin;
import com.boot.entity.Users;
import com.boot.service.AdminService;
import com.boot.service.UsersService;
import com.boot.util.PasswordUtil;

/**
 * Password compatibility migration on startup.
 *
 * - Ensure password columns can store BCrypt hashes
 * - Ensure users.is_legacy marker column exists
 * - Migrate plaintext passwords to BCrypt
 * - Keep 32-char legacy MD5 as-is and mark is_legacy=1, to be upgraded on first login
 */
@Component
public class PasswordMigrationConfig implements ApplicationRunner {

	@Autowired
	private AdminService adminService;

	@Autowired
	private UsersService usersService;

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Override
	public void run(ApplicationArguments args) {
		expandPasswordColumns();
		ensureUsersLegacyColumn();
		migrateAdminPasswords();
		migrateUserPasswords();
	}

	private void expandPasswordColumns() {
		try {
			jdbcTemplate.execute("ALTER TABLE admin MODIFY COLUMN password VARCHAR(100) NOT NULL");
			System.out.println("[PasswordMigration] admin.password column expanded to VARCHAR(100)");
		} catch (Exception e) {
			System.out.println("[PasswordMigration] admin column alter skipped: " + e.getMessage());
		}
		try {
			jdbcTemplate.execute("ALTER TABLE users MODIFY COLUMN password VARCHAR(100) NOT NULL");
			System.out.println("[PasswordMigration] users.password column expanded to VARCHAR(100)");
		} catch (Exception e) {
			System.out.println("[PasswordMigration] users column alter skipped: " + e.getMessage());
		}
	}

	private void ensureUsersLegacyColumn() {
		try {
			jdbcTemplate.execute("ALTER TABLE users ADD COLUMN is_legacy TINYINT(1) NOT NULL DEFAULT 0 COMMENT '1=legacy-md5,0=bcrypt' ");
			System.out.println("[PasswordMigration] users.is_legacy column created");
		} catch (Exception e) {
			System.out.println("[PasswordMigration] users.is_legacy column alter skipped: " + e.getMessage());
		}
	}

	private void migrateAdminPasswords() {
		List<Admin> admins = adminService.getAllAdmin();
		for (Admin admin : admins) {
			String pwd = admin.getPassword();
			if (pwd == null || PasswordUtil.isBcryptHash(pwd)) {
				continue;
			}
			if (PasswordUtil.isLegacyMd5Hash(pwd)) {
				// Legacy MD5 admin password: keep as-is for compatibility
				System.out.println("[PasswordMigration] Admin kept as legacy MD5: " + admin.getUsername());
				continue;
			}
			admin.setPassword(PasswordUtil.encode(pwd));
			adminService.updateAdmin(admin);
			System.out.println("[PasswordMigration] Admin plaintext password migrated to BCrypt: " + admin.getUsername());
		}
	}

	private void migrateUserPasswords() {
		List<Users> users = usersService.getAllUsers();
		for (Users user : users) {
			String pwd = user.getPassword();
			if (pwd == null) {
				continue;
			}

			if (PasswordUtil.isBcryptHash(pwd)) {
				if (user.getIsLegacy() == null || user.getIsLegacy() != 0) {
					user.setIsLegacy(0);
					usersService.updateUsers(user);
				}
				continue;
			}

			if (PasswordUtil.isLegacyMd5Hash(pwd)) {
				if (user.getIsLegacy() == null || user.getIsLegacy() != 1) {
					user.setIsLegacy(1);
					usersService.updateUsers(user);
				}
				System.out.println("[PasswordMigration] User kept as legacy MD5: " + user.getUsername());
				continue;
			}

			user.setPassword(PasswordUtil.encode(pwd));
			user.setIsLegacy(0);
			usersService.updateUsers(user);
			System.out.println("[PasswordMigration] User plaintext password migrated to BCrypt: " + user.getUsername());
		}
	}
}
