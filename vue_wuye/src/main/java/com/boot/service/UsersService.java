package com.boot.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.boot.entity.Users;

@Service("usersService")
public interface UsersService {
	public int insertUsers(Users users);

	public int updateUsers(Users users);

	public int deleteUsers(String usersid);

	public int deleteUsersByIds(String[] ids);

	public List<Users> getAllUsers();

	public List<Users> getUsersByCond(Users users);

	public List<Users> getUsersByLike(Users users);

	public Users getUsersById(String usersid);

	public int updateAiCount(Users users);

	// 登录后将legacy密码升级为BCrypt
	public int updatePasswordAfterMigration(Users users);

	public int approveUser(String usersid);

	public int rejectUser(String usersid);

	public List<Users> getUsersByLogin(Users users);
}
