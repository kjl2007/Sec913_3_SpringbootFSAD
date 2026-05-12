package mth.services;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import mth.models.Tasks;
import mth.models.Users;
import mth.repository.TasksRepository;
import mth.repository.UsersRepository;

@Service
public class TasksService {
	@Autowired
	TasksRepository TR;
	
	@Autowired
	UsersRepository UR;
	
	@Autowired
	JwtService JWT;
	
	public Object getTasks() {
		return TR.findAll();
	}
	
	public Object getMyTasks(String token) {
		Map<String, Object> response = new HashMap<>();
		try {
			Users user = getUserFromToken(token);
			return TR.findByAssignedTo(user.getId());
		}catch(Exception e) {
			response.put("code", 500);
			response.put("message", e.getMessage());
		}
		return response;
	}
	
	public Object addTask(Tasks T, String token) {
		Map<String, Object> response = new HashMap<>();
		try {
			if(T.getTitle() == null || T.getTitle().trim().isEmpty()) {
				response.put("code", 400);
				response.put("message", "Task title is required");
				return response;
			}
			
			Users user = getUserFromToken(token);
			T.setTitle(T.getTitle().trim());
			if(T.getDescription() == null)
				T.setDescription("");
			if(T.getStatus() == null || T.getStatus().trim().isEmpty())
				T.setStatus("Pending");
			T.setCreatedBy(user.getId());
			TR.save(T);
			
			response.put("code", 200);
			response.put("message", "Task added successfully");
			response.put("task", T);
		}catch(Exception e) {
			response.put("code", 500);
			response.put("message", e.getMessage());
		}
		return response;
	}
	
	public Object assignTask(Long id, Map<String, Object> data) {
		Map<String, Object> response = new HashMap<>();
		try {
			Object assignedToValue = data.get("assignedTo");
			if(assignedToValue == null)
				assignedToValue = data.get("userId");
			if(assignedToValue == null || assignedToValue.toString().trim().isEmpty()) {
				response.put("code", 400);
				response.put("message", "Select user to assign task");
				return response;
			}
			
			Tasks task = TR.findById(id).orElse(null);
			if(task == null) {
				response.put("code", 404);
				response.put("message", "Task not found");
				return response;
			}
			
			Long assignedTo = Long.valueOf(assignedToValue.toString());
			if(!UR.existsById(assignedTo)) {
				response.put("code", 404);
				response.put("message", "User not found");
				return response;
			}
			
			task.setAssignedTo(assignedTo);
			TR.save(task);
			
			response.put("code", 200);
			response.put("message", "Task assigned successfully");
			response.put("task", task);
		}catch(Exception e) {
			response.put("code", 500);
			response.put("message", e.getMessage());
		}
		return response;
	}
	
	public Object deleteTask(Long id) {
		Map<String, Object> response = new HashMap<>();
		try {
			if(!TR.existsById(id)) {
				response.put("code", 404);
				response.put("message", "Task not found");
				return response;
			}
			
			TR.deleteById(id);
			response.put("code", 200);
			response.put("message", "Task deleted successfully");
		}catch(Exception e) {
			response.put("code", 500);
			response.put("message", e.getMessage());
		}
		return response;
	}
	
	private Users getUserFromToken(String token) throws Exception {
		Map<String, Object> payload = JWT.validateJWT(token);
		String email = (String) payload.get("username");
		return (Users) UR.findByEmail(email);
	}
}
