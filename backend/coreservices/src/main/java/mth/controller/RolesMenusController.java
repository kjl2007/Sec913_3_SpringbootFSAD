package mth.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import mth.models.Menus;
import mth.models.Roles;
import mth.services.RolesMenusService;

@CrossOrigin(origins = "*")
@RestController
public class RolesMenusController {
	@Autowired
	RolesMenusService RMS;
	
	@GetMapping("/roles")
	public Object getRoles() {
		return RMS.getRoles();
	}
	
	@PostMapping("/roles")
	public Object addRole(@RequestBody Roles R) {
		return RMS.addRole(R);
	}
	
	@GetMapping("/menus")
	public Object getMenus() {
		return RMS.getMenus();
	}
	
	@PostMapping("/menus")
	public Object addMenu(@RequestBody Menus M) {
		return RMS.addMenu(M);
	}
	
	@PostMapping("/role-mappings")
	public Object mapRoleMenus(@RequestBody Map<String, Object> data) {
		return RMS.mapRoleMenus(data);
	}
}
