package com.boot.dao;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import com.boot.entity.Users;

@Repository("usersDAO")
@Mapper
public interface UsersDAO {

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
