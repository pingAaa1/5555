package com.boot.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.alibaba.fastjson.JSONObject;
import com.boot.entity.Admin;
import com.boot.entity.Users;
import com.boot.service.AdminService;
import com.boot.service.UsersService;
import com.boot.util.JwtUtil;
import com.boot.util.PasswordUtil;

@RestController
@RequestMapping(value = "/login", produces = "application/json; charset=utf-8")
public class LoginController extends BaseController {

	@Autowired
	private AdminService adminService;

	@Autowired
	private UsersService usersService;

	@PostMapping(value = "login.action")
	@ResponseBody
	public Map<String, Object> login(@RequestBody String jsonStr) {
		Map<String, Object> map = new HashMap<String, Object>();
		JSONObject obj = JSONObject.parseObject(jsonStr);
		String username = obj.getString("username");
		String password = obj.getString("password");
		Admin adminEntity = new Admin();
		adminEntity.setUsername(username);
		List<Admin> adminlist = this.adminService.getAdminByCond(adminEntity);
		if (adminlist.size() == 0) {
			map.put("success", false);
			map.put("message", "用户名不存在");
		} else {
			Admin admin = adminlist.get(0);
			if (checkAndUpgradeLegacyAdminPassword(admin, password)) {
				String token = JwtUtil.generateToken(admin.getAdminid(), "admin");
				map.put("success", true);
				map.put("message", "登录成功");
				map.put("adminid", admin.getAdminid());
				map.put("adminname", admin.getUsername());
				map.put("realname", admin.getRealname());
				map.put("role", "管理员");
				map.put("token", token);
			} else {
				map.put("success", false);
				map.put("message", "密码错误");
			}
		}
		return map;
	}

	@PostMapping(value = "userLogin.action")
	@ResponseBody
	public Map<String, Object> userLogin(@RequestBody String jsonStr) {
		Map<String, Object> map = new HashMap<String, Object>();
		JSONObject obj = JSONObject.parseObject(jsonStr);
		String username = obj.getString("username");
		String password = obj.getString("password");

		Users userEntity = new Users();
		userEntity.setUsername(username);
		List<Users> byName = this.usersService.getUsersByCond(userEntity);
		if (byName.size() == 0) {
			map.put("success", false);
			map.put("message", "用户名不存在");
		} else {
			Users user = byName.get(0);
			if ("待审核".equals(user.getStatus())) {
				map.put("success", false);
				map.put("message", "账号正在审核中，请耐心等待");
			} else if ("已拒绝".equals(user.getStatus())) {
				map.put("success", false);
				map.put("message", "账号审核未通过，请联系管理员");
			} else if (checkAndUpgradeLegacyPassword(user, password)) {
				String token = JwtUtil.generateToken(user.getUsersid(), user.getUsertype());
				map.put("success", true);
				map.put("message", "登录成功");
				map.put("usersid", user.getUsersid());
				map.put("username", user.getUsername());
				map.put("realname", user.getRealname());
				map.put("usertype", user.getUsertype());
				map.put("token", token);
			} else {
				map.put("success", false);
				map.put("message", "密码错误");
			}
		}
		return map;
	}

	@GetMapping("exit.action")
	@ResponseBody
	public Map<String, Object> exit() {
		Map<String, Object> map = new HashMap<String, Object>();
		map.put("success", true);
		return map;
	}

	/**
	 * 支持两类密码：
	 * 1) BCrypt: 直接校验
	 * 2) legacy MD5(32位): 校验成功后静默升级为BCrypt并清除is_legacy
	 */
	private boolean checkAndUpgradeLegacyPassword(Users user, String rawPassword) {
		String stored = user.getPassword();

		if (PasswordUtil.isBcryptHash(stored)) {
			return PasswordUtil.matches(rawPassword, stored);
		}

		if (PasswordUtil.isLegacyMd5Hash(stored) && PasswordUtil.matchesLegacyMd5(rawPassword, stored)) {
			Users update = new Users();
			update.setUsersid(user.getUsersid());
			update.setPassword(PasswordUtil.encode(rawPassword));
			update.setIsLegacy(0);
			this.usersService.updatePasswordAfterMigration(update);
			return true;
		}

		return false;
	}

	private boolean checkAndUpgradeLegacyAdminPassword(Admin admin, String rawPassword) {
		String stored = admin.getPassword();

		if (PasswordUtil.isBcryptHash(stored)) {
			return PasswordUtil.matches(rawPassword, stored);
		}

		if (PasswordUtil.isLegacyMd5Hash(stored) && PasswordUtil.matchesLegacyMd5(rawPassword, stored)) {
			admin.setPassword(PasswordUtil.encode(rawPassword));
			this.adminService.updateAdmin(admin);
			return true;
		}

		return false;
	}
}
