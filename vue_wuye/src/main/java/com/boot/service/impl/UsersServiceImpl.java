package com.boot.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.boot.dao.UsersDAO;
import com.boot.entity.Users;
import com.boot.service.UsersService;

@Service("usersService")
public class UsersServiceImpl implements UsersService {
	@Autowired
	private UsersDAO usersDAO;

	@Override
	public int insertUsers(Users users) {
		return this.usersDAO.insertUsers(users);
	}

	@Override
	public int updateUsers(Users users) {
		return this.usersDAO.updateUsers(users);
	}

	@Override
	public int deleteUsers(String usersid) {
		return this.usersDAO.deleteUsers(usersid);
	}

	@Override
	public int deleteUsersByIds(String[] ids) {
		return this.usersDAO.deleteUsersByIds(ids);
	}

	@Override
	public List<Users> getAllUsers() {
		return this.usersDAO.getAllUsers();
	}

	@Override
	public List<Users> getUsersByCond(Users users) {
		return this.usersDAO.getUsersByCond(users);
	}

	@Override
	public List<Users> getUsersByLike(Users users) {
		return this.usersDAO.getUsersByLike(users);
	}

	@Override
	public Users getUsersById(String usersid) {
		return this.usersDAO.getUsersById(usersid);
	}

	@Override
	public int updateAiCount(Users users) {
		return this.usersDAO.updateAiCount(users);
	}

	@Override
	public int updatePasswordAfterMigration(Users users) {
		return this.usersDAO.updatePasswordAfterMigration(users);
	}

	@Override
	public int approveUser(String usersid) {
		return this.usersDAO.approveUser(usersid);
	}

	@Override
	public int rejectUser(String usersid) {
		return this.usersDAO.rejectUser(usersid);
	}

	@Override
	public List<Users> getUsersByLogin(Users users) {
		return this.usersDAO.getUsersByLogin(users);
	}
}
