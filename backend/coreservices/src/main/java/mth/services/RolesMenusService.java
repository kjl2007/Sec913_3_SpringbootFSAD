package mth.services;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import mth.models.Menus;
import mth.models.Roles;
import mth.models.Rolesmapping;
import mth.repository.MenusRepository;
import mth.repository.RolesRepository;
import mth.repository.RolesmappingRepository;

@Service
public class RolesMenusService {
	@Autowired
	RolesRepository RR;
	
	@Autowired
	MenusRepository MR;
	
	@Autowired
	RolesmappingRepository RMR;
	
	public Object getRoles() {
		return RR.findAll();
	}
	
	public Object getMenus() {
		return MR.findAll();
	}
	
	public Object addRole(Roles R) {
		Map<String, Object> response = new HashMap<>();
		try {
			if(R.getRolename() == null || R.getRolename().trim().isEmpty()) {
				response.put("code", 400);
				response.put("message", "Role name is required");
				return response;
			}
			
			R.setRole(RR.getMaxRole() + 1);
			R.setRolename(R.getRolename().trim());
			RR.save(R);
			
			response.put("code", 200);
			response.put("message", "Role added successfully");
			response.put("role", R);
		}catch(Exception e) {
			response.put("code", 500);
			response.put("message", e.getMessage());
		}
		return response;
	}
	
	public Object addMenu(Menus M) {
		Map<String, Object> response = new HashMap<>();
		try {
			if(M.getMenu() == null || M.getMenu().trim().isEmpty()) {
				response.put("code", 400);
				response.put("message", "Menu name is required");
				return response;
			}
			
			M.setMid(MR.getMaxMid() + 1);
			M.setMenu(M.getMenu().trim());
			if(M.getIcon() == null || M.getIcon().trim().isEmpty())
				M.setIcon("dashboard.png");
			MR.save(M);
			
			response.put("code", 200);
			response.put("message", "Menu added successfully");
			response.put("menu", M);
		}catch(Exception e) {
			response.put("code", 500);
			response.put("message", e.getMessage());
		}
		return response;
	}
	
	@SuppressWarnings("unchecked")
	public Object mapRoleMenus(Map<String, Object> data) {
		Map<String, Object> response = new HashMap<>();
		try {
			Object roleValue = data.get("role");
			if(roleValue == null)
				roleValue = data.get("roleid");
			if(roleValue == null)
				roleValue = data.get("roleId");
			
			if(roleValue == null || roleValue.toString().trim().isEmpty()) {
				response.put("code", 400);
				response.put("message", "Select role");
				return response;
			}
			
			Object menuIdsValue = data.get("menuIds");
			if(menuIdsValue == null)
				menuIdsValue = data.get("menus");
			if(menuIdsValue == null)
				menuIdsValue = data.get("menu");
			
			Long role = Long.valueOf(roleValue.toString());
			List<Object> menuIds = new ArrayList<>();
			if(menuIdsValue instanceof List<?>)
				menuIds.addAll((List<Object>) menuIdsValue);
			else if(menuIdsValue != null)
				menuIds.add(menuIdsValue);
			
			if(menuIds == null || menuIds.isEmpty()) {
				response.put("code", 400);
				response.put("message", "Select at least one menu");
				return response;
			}
			
			List<Long> savedMenuIds = new ArrayList<>();
			for(Object menuId : menuIds) {
				if(menuId == null || menuId.toString().trim().isEmpty())
					continue;
				savedMenuIds.add(Long.valueOf(menuId.toString()));
			}
			
			if(savedMenuIds.isEmpty()) {
				response.put("code", 400);
				response.put("message", "Select at least one menu");
				return response;
			}
			
			RMR.deleteByRole(role);
			List<Rolesmapping> savedMappings = new ArrayList<>();
			for(Long mid : savedMenuIds) {
				Rolesmapping mapping = new Rolesmapping();
				mapping.setRole(role);
				mapping.setMid(mid);
				savedMappings.add(RMR.save(mapping));
			}
			
			response.put("code", 200);
			response.put("message", "Role menu mapping saved successfully");
			response.put("mappings", savedMappings);
			response.put("menus", MR.findAllById(savedMenuIds));
		}catch(Exception e) {
			response.put("code", 500);
			response.put("message", e.getMessage());
		}
		return response;
	}
}
