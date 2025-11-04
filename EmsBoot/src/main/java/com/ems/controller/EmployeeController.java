package com.ems.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import com.ems.model.Employee;
import com.ems.service.EmployeeService;

import jakarta.servlet.http.HttpSession;
import jakarta.websocket.server.PathParam;

@Controller
public class EmployeeController {
	private EmployeeService service;

	public EmployeeController(EmployeeService service) {
		super();
		this.service = service;
	}

	@RequestMapping("/")
	public ModelAndView home() {
		return new ModelAndView("index.jsp");
	}

	@RequestMapping("/saveemployee")
	public ModelAndView saveEmployee(@ModelAttribute Employee employee) {
		Employee obj = service.saveEmployee(employee);
		ModelAndView mv = new ModelAndView("register.jsp");
		if (obj != null) {
			mv.addObject("status", "Registered Successfully");
		} else {
			mv.addObject("status", "Registration Failed");
		}
		return mv;

	}

	@RequestMapping("/login")
	public ModelAndView checkLogin(@RequestParam String email, @RequestParam String password, HttpSession session) {
		ModelAndView mv;
		if (email.equals("admin@cg.com") && password.equals("admin@cg")) {
			session.setAttribute("email", email);
			mv = new ModelAndView("admin.jsp");
		} else {
			Employee employee = service.checkEmployee(email, password);
			if (employee.getId() == 0) {
				mv = new ModelAndView("login.jsp");
				mv.addObject("status", "Invalid Email or Password");
			} else {
				session.setAttribute("email", email);
				mv = new ModelAndView("employee.jsp");
			}
		}
		return mv;
	}

	@RequestMapping("/findAll")
	public ModelAndView getAllEmployees() {
		List<Employee> empList = service.getAllEmployees();
		ModelAndView mv = new ModelAndView("viewemps.jsp");
		mv.addObject("empList", empList);
		return mv;
	}

	@RequestMapping("/findByEmail")
	public ModelAndView searchEmployee(@RequestParam String email) {
		Employee employee = service.searchEmployee(email);
		ModelAndView mv;
		if (employee.getId() == 0) {
			mv = new ModelAndView("search.jsp");
			mv.addObject("status", "Employee Not Found...");
		} else {
			mv = new ModelAndView("viewemp.jsp");
			mv.addObject("employee", employee);
		}
		return mv;
	}

	@RequestMapping("/edituser")
	public ModelAndView editEmployee(@ModelAttribute Employee employee) {
		Employee obj = service.searchEmployee(employee.getEmail());
		employee.setPassword(obj.getPassword());
		service.saveEmployee(employee);
		ModelAndView mv = new ModelAndView("findAll");
		return mv;
	}

	@RequestMapping("/delete")
	public ModelAndView deleteEmployee(@RequestParam int id) {
		service.deleteEmployee(id);
		ModelAndView mv = new ModelAndView("findAll");
		return mv;
	}
	
	@RequestMapping("/logout")
	public ModelAndView logout(HttpSession session) {
		session.invalidate();
		return new ModelAndView("index.jsp");
	}
	
	@RequestMapping("/viewprofile")
	public ModelAndView getProfile(HttpSession session) {
		String email =(String)session.getAttribute("email");
		Employee employee = service.searchEmployee(email);
		ModelAndView mv = new ModelAndView("viewprofile.jsp");
		mv.addObject("employee", employee);
		return mv;	
	}
}