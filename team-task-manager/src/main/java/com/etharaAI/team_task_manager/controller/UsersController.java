package com.etharaAI.team_task_manager.controller;

import com.etharaAI.team_task_manager.advices.APIResponse;
import com.etharaAI.team_task_manager.dto.UpdateRequestDTO;
import com.etharaAI.team_task_manager.dto.UserDTO;
import com.etharaAI.team_task_manager.dto.UserDropdownDTO;
import com.etharaAI.team_task_manager.service.UserDetailsImplService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/users")
public class UsersController {

    private final UserDetailsImplService userService;

    @GetMapping("/get/{id}")
    public ResponseEntity<APIResponse<UserDTO>> getUser(@PathVariable Long id)  {
        return new ResponseEntity<>(new APIResponse<>(userService.getUser(id)), HttpStatus.OK);
    }

    @GetMapping("/getAll")
    public ResponseEntity<APIResponse<List<UserDropdownDTO>>> getAllUsers() {
        return new ResponseEntity<>(new APIResponse<>(userService.getAllUsers()), HttpStatus.OK);
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<APIResponse<Long>> updateUser(@PathVariable Long id, @RequestBody UpdateRequestDTO updateRequestDTO){
        return new ResponseEntity<>(new APIResponse<>(userService.updateUser(id, updateRequestDTO)), HttpStatus.CREATED);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<APIResponse<Map<String, String>>> deleteUser(@PathVariable Long id){
        return new ResponseEntity<>(new APIResponse<>(userService.deleteUser(id)), HttpStatus.OK);
    }

    @GetMapping("/make-admin/{id}")
    public ResponseEntity<APIResponse<Map<String, String>>> makeManager(@PathVariable Long id){
        return new ResponseEntity<>(new APIResponse<>(userService.makeManager(id)), HttpStatus.OK);
    }


}
