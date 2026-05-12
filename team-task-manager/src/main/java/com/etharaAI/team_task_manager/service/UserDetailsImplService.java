package com.etharaAI.team_task_manager.service;

import com.etharaAI.team_task_manager.dto.UpdateRequestDTO;
import com.etharaAI.team_task_manager.dto.UserDTO;
import com.etharaAI.team_task_manager.entity.Project;
import com.etharaAI.team_task_manager.entity.Task;
import com.etharaAI.team_task_manager.entity.Users;
import com.etharaAI.team_task_manager.enums.Role;
import com.etharaAI.team_task_manager.exception.AccessDeniedException2;
import com.etharaAI.team_task_manager.exception.ProjectNotFoundException;
import com.etharaAI.team_task_manager.repository.ProjectRepository;
import com.etharaAI.team_task_manager.repository.TaskRepository;
import com.etharaAI.team_task_manager.repository.UsersRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserDetailsImplService implements UserDetailsService {

    private final UsersRepository usersRepository;
    private final ProjectRepository projectRepository;
    private final TaskRepository taskRepository;

    private final ModelMapper modelMapper;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return usersRepository.findByUsername(username).orElse(null);
    }

    @Transactional
    public Map<String, String> makeManager(Long id){
        Users user = usersRepository.findById(id).orElseThrow(()-> new UsernameNotFoundException("User not found"));
        user.setRole(Role.MANAGER);
        usersRepository.save(user);
        return Map.of("manager-creation", "success");
    }

    @Transactional
    public Long updateUser(Long id, UpdateRequestDTO updateRequestDTO){
        Users user = usersRepository.findById(id).orElseThrow(()-> new UsernameNotFoundException("User not found"));

        if(updateRequestDTO.getEmail()!=null){
            user.setEmail(updateRequestDTO.getEmail());
        }

        if(updateRequestDTO.getProjectId()!=null){
            Project project = projectRepository.findById(updateRequestDTO.getProjectId()).orElseThrow(() -> new ProjectNotFoundException("Project with id "+ updateRequestDTO.getProjectId()+" does not exists"));
            if(user.getProject() != null){
                user.getProject().getMembers().remove(user);
                user.getTasks().clear();
            }
            user.setProject(project);
            project.getMembers().add(user);
        }

        if(updateRequestDTO.getTaskIds() != null){
            List<Task> tasks = taskRepository.findAllById(updateRequestDTO.getTaskIds());
            for(Task task : new ArrayList<>(user.getTasks())){
                task.setAssignedMember(null);
            }
            for(Task task : tasks){
                task.setAssignedMember(user);
            }
            user.setTasks(tasks);
        }

        if(updateRequestDTO.getUsername()!=null){
            user.setUsername(updateRequestDTO.getUsername());
        }

        usersRepository.save(user);

        return id;

    }

    public UserDTO getUser(Long id)  {
        Users user = usersRepository.findById(id).orElseThrow(()-> new UsernameNotFoundException("User not found"));
        if(!isOwner(user)){
            throw new AccessDeniedException2("Cannot view someone else's profile");
        }
        return modelMapper.map(user, UserDTO.class);
    }


    public Map<String, String> deleteUser(Long id){
        Users user = usersRepository.findById(id).orElseThrow(()-> new UsernameNotFoundException("User not found"));
        usersRepository.delete(user);
        return Map.of("user-deletion", "success");
    }

    public List<UserDTO> getAllUsers(){
        Users loggedUser = (Users)SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if(!loggedUser.getRole().name().equals("MANAGER") && !loggedUser.getRole().name().equals("ADMIN")){
            throw new AccessDeniedException2("Cannot access this url");
        }
        return usersRepository.findAll()
                .stream()
                .map(user -> modelMapper.map(user, UserDTO.class))
                .collect(Collectors.toList());
    }

    private boolean isOwner(Users user){
        Users owner = (Users)SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return owner.getId().equals(user.getId());
    }




}
