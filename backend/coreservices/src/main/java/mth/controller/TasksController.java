package mth.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import mth.models.Tasks;
import mth.services.TasksService;

@CrossOrigin(origins = "*")
@RestController
public class TasksController {
	@Autowired
	TasksService TS;
	
	@GetMapping("/tasks")
	public Object getTasks() {
		return TS.getTasks();
	}
	
	@GetMapping("/tasks/my")
	public Object getMyTasks(@RequestHeader("Token") String token) {
		return TS.getMyTasks(token);
	}
	
	@PostMapping("/tasks")
	public Object addTask(@RequestBody Tasks T, @RequestHeader("Token") String token) {
		return TS.addTask(T, token);
	}
	
	@PutMapping("/tasks/{id}/assign")
	public Object assignTask(@PathVariable Long id, @RequestBody Map<String, Object> data) {
		return TS.assignTask(id, data);
	}
	
	@DeleteMapping("/tasks/{id}")
	public Object deleteTask(@PathVariable Long id) {
		return TS.deleteTask(id);
	}
}
