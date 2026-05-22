package com.etharaAI.team_task_manager.controller;

import com.etharaAI.team_task_manager.advices.APIResponse;
import com.etharaAI.team_task_manager.dto.MemberUpdateDTO;
import com.etharaAI.team_task_manager.dto.ProjectCreationDTO;
import com.etharaAI.team_task_manager.dto.ProjectDTO;
import com.etharaAI.team_task_manager.dto.ProjectDropdownDTO;
import com.etharaAI.team_task_manager.entity.Users;
import com.etharaAI.team_task_manager.enums.ProjectStatus;
import com.etharaAI.team_task_manager.service.ProjectService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/projects")
public class ProjectController {

    private final ProjectService projectService;

    @PostMapping("/create")
    public ResponseEntity<APIResponse<Long>> createProject(@Valid @RequestBody ProjectCreationDTO projectCreationDTO){
        return new ResponseEntity<>(new APIResponse<>(projectService.createProject(projectCreationDTO)), HttpStatus.CREATED);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<APIResponse<Map<String, String>>> deleteProject(@PathVariable Long id){
        return new ResponseEntity<>(new APIResponse<>(projectService.deleteProject(id)), HttpStatus.OK);
    }

    @PutMapping("/add/{id}")
    public ResponseEntity<APIResponse<Map<String, String>>> addMembers(@PathVariable Long id, @RequestBody MemberUpdateDTO memberUpdateDTO){
        return new ResponseEntity<>(new APIResponse<>(projectService.addMember(id, memberUpdateDTO.getMembers())), HttpStatus.OK);
    }

    @PutMapping("/remove/{id}")
    public ResponseEntity<APIResponse<Map<String, String>>> removeMembers(@PathVariable Long id, @RequestBody MemberUpdateDTO memberUpdateDTO){
        return new ResponseEntity<>(new APIResponse<>(projectService.removeMember(id, memberUpdateDTO.getMembers())), HttpStatus.OK);
    }

    @GetMapping("/get/{id}")
    public ResponseEntity<APIResponse<ProjectDTO>> getProject(@PathVariable Long id){
        return new ResponseEntity<>(new APIResponse<>(projectService.getProjectById(id)), HttpStatus.OK);
    }

    @GetMapping("/get/status")
    public ResponseEntity<APIResponse<List<ProjectDTO>>> getAllProjectsByStatus(@RequestParam ProjectStatus value){
        return new ResponseEntity<>(new APIResponse<>(projectService.getProjectByStatus(value)), HttpStatus.OK);
    }

    @GetMapping("/get/startDate")
    public ResponseEntity<APIResponse<List<ProjectDTO>>> getAllProjectsByStartDate(@RequestParam LocalDate value){
        return new ResponseEntity<>(new APIResponse<>(projectService.getProjectByStartDate(value)), HttpStatus.OK);
    }

    @GetMapping("/get/endDate")
    public ResponseEntity<APIResponse<List<ProjectDTO>>> getAllProjectsByEndDate(@RequestParam LocalDate value){
        return new ResponseEntity<>(new APIResponse<>(projectService.getProjectByStartDate(value)), HttpStatus.OK);
    }

    @GetMapping("/get/name")
    public ResponseEntity<APIResponse<ProjectDTO>> getAllProjectName(@RequestParam String value){
        return new ResponseEntity<>(new APIResponse<>(projectService.getProjectByName(value)), HttpStatus.OK);
    }

    @GetMapping("/getAll")
    public ResponseEntity<APIResponse<List<ProjectDropdownDTO>>> getAllProject(){
        return new ResponseEntity<>(new APIResponse<>(projectService.getAllProjectNames()), HttpStatus.OK);
    }



}
