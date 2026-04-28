package com.boot.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.alibaba.fastjson.JSONObject;
import com.boot.entity.Users;
import com.boot.service.UsersService;
import com.boot.util.PasswordUtil;
import com.boot.util.VeDate;
import com.github.pagehelper.Page;

@RestController
@RequestMapping(value = "/users", produces = "application/json; charset=utf-8")
public class UsersController extends BaseController {

	@Autowired
	private UsersService usersService;

	// 预处理 获取基础参数
	@GetMapping(value = "createUsers.action")
	@ResponseBody
	public Map<String, Object> createUsers() {
		Map<String, Object> map = new HashMap<String, Object>();
		map.put("today", VeDate.getStringDateShort());
		return map;
	}

	// 新增社区用户（管理员添加，直接审核通过）
	@PostMapping(value = "insertUsers.action")
	@ResponseBody
	public Map<String, Object> insertUsers(@RequestBody String jsonStr, HttpServletRequest request) {
		Map<String, Object> map = new HashMap<String, Object>();
		// 角色校验：仅 admin 可操作
		String role = (String) request.getAttribute("currentUserRole");
		if (!"admin".equals(role)) {
			map.put("success", false);
			map.put("code", 403);
			map.put("message", "403 Forbidden 越权访问");
			return map;
		}
		JSONObject obj = JSONObject.parseObject(jsonStr);
		Users users = new Users();
		users.setUsername(obj.getString("username"));
		users.setPassword(PasswordUtil.encode(obj.getString("password")));
		users.setRealname(obj.getString("realname"));
		users.setSex(obj.getString("sex"));
		users.setBirthday(obj.getString("birthday"));
		users.setBuildsid(obj.getString("buildsid"));
		users.setAddress(obj.getString("address"));
		users.setContact(obj.getString("contact"));
		users.setAddtime(VeDate.getStringDateShort());
		users.setMemo("");
		users.setUsertype(obj.getString("usertype"));
		users.setStatus("已通过");
		int num = this.usersService.insertUsers(users);
		if (num > 0) {
			map.put("success", true);
			map.put("code", num);
			map.put("message", "保存成功");
		} else {
			map.put("success", false);
			map.put("code", num);
			map.put("message", "保存失败");
		}
		return map;
	}

	// 用户自助注册（需要管理员审核）
	@PostMapping(value = "register.action")
	@ResponseBody
	public Map<String, Object> register(@RequestBody String jsonStr) {
		Map<String, Object> map = new HashMap<String, Object>();
		JSONObject obj = JSONObject.parseObject(jsonStr);
		Users checkUser = new Users();
		checkUser.setUsername(obj.getString("username"));
		java.util.List<Users> existing = this.usersService.getUsersByLike(checkUser);
		for (Users u : existing) {
			if (u.getUsername().equals(obj.getString("username"))) {
				map.put("success", false);
				map.put("code", 0);
				map.put("message", "用户名已存在，请更换");
				return map;
			}
		}
		Users users = new Users();
		users.setUsername(obj.getString("username"));
		users.setPassword(PasswordUtil.encode(obj.getString("password")));
		users.setRealname(obj.getString("realname"));
		users.setSex(obj.getString("sex"));
		users.setBirthday(obj.getString("birthday"));
		users.setBuildsid(obj.getString("buildsid"));
		users.setAddress(obj.getString("address"));
		users.setContact(obj.getString("contact"));
		users.setAddtime(VeDate.getStringDateShort());
		users.setMemo("");
		users.setUsertype(obj.getString("usertype"));
		users.setStatus("待审核");
		int num = this.usersService.insertUsers(users);
		if (num > 0) {
			map.put("success", true);
			map.put("code", num);
			map.put("message", "注册成功，请等待管理员审核");
		} else {
			map.put("success", false);
			map.put("code", num);
			map.put("message", "注册失败，请稍后再试");
		}
		return map;
	}

	// 审核通过（仅 admin）
	@GetMapping(value = "approveUser.action")
	@ResponseBody
	public Map<String, Object> approveUser(String id, HttpServletRequest request) {
		Map<String, Object> map = new HashMap<String, Object>();
		String role = (String) request.getAttribute("currentUserRole");
		if (!"admin".equals(role)) {
			map.put("success", false);
			map.put("code", 403);
			map.put("message", "403 Forbidden 越权访问");
			return map;
		}
		int num = this.usersService.approveUser(id);
		if (num > 0) {
			map.put("success", true);
			map.put("code", num);
			map.put("message", "审核通过");
		} else {
			map.put("success", false);
			map.put("code", num);
			map.put("message", "操作失败");
		}
		return map;
	}

	// 审核拒绝（仅 admin）
	@GetMapping(value = "rejectUser.action")
	@ResponseBody
	public Map<String, Object> rejectUser(String id, HttpServletRequest request) {
		Map<String, Object> map = new HashMap<String, Object>();
		String role = (String) request.getAttribute("currentUserRole");
		if (!"admin".equals(role)) {
			map.put("success", false);
			map.put("code", 403);
			map.put("message", "403 Forbidden 越权访问");
			return map;
		}
		int num = this.usersService.rejectUser(id);
		if (num > 0) {
			map.put("success", true);
			map.put("code", num);
			map.put("message", "已拒绝");
		} else {
			map.put("success", false);
			map.put("code", num);
			map.put("message", "操作失败");
		}
		return map;
	}

	// 按主键删除一个社区用户（仅 admin）
	@GetMapping(value = "deleteUsers.action")
	@ResponseBody
	public Map<String, Object> deleteUsers(String id, HttpServletRequest request) {
		Map<String, Object> map = new HashMap<String, Object>();
		String role = (String) request.getAttribute("currentUserRole");
		if (!"admin".equals(role)) {
			map.put("success", false);
			map.put("code", 403);
			map.put("message", "403 Forbidden 越权访问");
			return map;
		}
		int num = this.usersService.deleteUsers(id);
		if (num > 0) {
			map.put("success", true);
			map.put("code", num);
			map.put("message", "删除成功");
		} else {
			map.put("success", false);
			map.put("code", num);
			map.put("message", "删除失败");
		}
		return map;
	}

	// 按主键批量删除社区用户（仅 admin）
	@PostMapping(value = "deleteUsersByIds.action")
	@ResponseBody
	public Map<String, Object> deleteUsersByIds(@RequestBody String[] ids, HttpServletRequest request) {
		Map<String, Object> map = new HashMap<String, Object>();
		String role = (String) request.getAttribute("currentUserRole");
		if (!"admin".equals(role)) {
			map.put("success", false);
			map.put("code", 403);
			map.put("message", "403 Forbidden 越权访问");
			return map;
		}
		int num = 0;
		for (String usersid : ids) {
			num += this.usersService.deleteUsers(usersid);
		}
		if (num > 0) {
			map.put("success", true);
			map.put("code", num);
			map.put("message", "删除成功");
		} else {
			map.put("success", false);
			map.put("code", num);
			map.put("message", "删除失败");
		}
		return map;
	}

	// 修改社区用户
	@PostMapping(value = "updateUsers.action")
	@ResponseBody
	public Map<String, Object> updateUsers(@RequestBody String jsonStr) {
		JSONObject obj = JSONObject.parseObject(jsonStr);
		Users users = this.usersService.getUsersById(obj.getString("usersid"));
		users.setUsername(obj.getString("username"));
		users.setRealname(obj.getString("realname"));
		users.setSex(obj.getString("sex"));
		users.setBirthday(obj.getString("birthday"));
		users.setBuildsid(obj.getString("buildsid"));
		users.setAddress(obj.getString("address"));
		users.setContact(obj.getString("contact"));
		users.setMemo(obj.getString("memo"));

		Map<String, Object> map = new HashMap<String, Object>();
		int num = this.usersService.updateUsers(users);
		if (num > 0) {
			map.put("success", true);
			map.put("code", num);
			map.put("message", "修改成功");
		} else {
			map.put("success", false);
			map.put("code", num);
			map.put("message", "修改失败");
		}
		return map;
	}

	// 查询全部社区用户数据
	@GetMapping(value = "getAllUsers.action")
	@ResponseBody
	public List<Users> getAllUsers() {
		return this.usersService.getAllUsers();
	}

	// 查询全部社区用户数据（下拉菜单）
	@GetMapping(value = "getUsersMap.action")
	@ResponseBody
	public Map<String, Object> getUsersMap(String keywords) {
		Map<String, Object> map = new HashMap<String, Object>();
		Users users = new Users();
		users.setUsername(keywords);
		List<Users> list = this.usersService.getUsersByLike(users);
		map.put("data", list);
		map.put("total", list.size());
		return map;
	}

	// 分页查询社区用户
	@GetMapping(value = "getUsersByPage.action")
	@ResponseBody
	public Map<String, Object> getUsersByPage(@RequestParam(defaultValue = "1") Integer page,
			@RequestParam(defaultValue = "10") Integer limit,
			@RequestParam(required = false) String usertype,
			@RequestParam(required = false) String status) {
		Map<String, Object> map = new HashMap<String, Object>();
		Page<Users> pager = com.github.pagehelper.PageHelper.startPage(page, limit);
		Users users = new Users();
		users.setUsertype(usertype);
		users.setStatus(status);
		List<Users> list = this.usersService.getUsersByLike(users);
		map.put("count", pager.getTotal());
		map.put("total", list.size());
		map.put("data", list);
		map.put("code", 0);
		map.put("msg", "");
		map.put("page", page);
		map.put("limit", limit);
		return map;
	}

	// 带关键字分页查询社区用户
	@GetMapping(value = "getUsers.action")
	@ResponseBody
	public Map<String, Object> getUsers(@RequestParam(defaultValue = "1") Integer page,
			@RequestParam(defaultValue = "10") Integer limit,
			@RequestParam(required = false) String keywords,
			@RequestParam(required = false) String usertype,
			@RequestParam(required = false) String status) {
		Map<String, Object> map = new HashMap<String, Object>();
		Page<Users> pager = com.github.pagehelper.PageHelper.startPage(page, limit);
		Users users = new Users();
		users.setUsername(keywords);
		users.setUsertype(usertype);
		users.setStatus(status);
		List<Users> list = this.usersService.getUsersByLike(users);
		map.put("count", pager.getTotal());
		map.put("total", list.size());
		map.put("data", list);
		map.put("code", 0);
		map.put("msg", "");
		map.put("page", page);
		map.put("limit", limit);
		return map;
	}

	// 按主键查询社区用户
	@GetMapping(value = "getUsersById.action")
	@ResponseBody
	public Users getUsersById(String id) {
		return this.usersService.getUsersById(id);
	}
}
