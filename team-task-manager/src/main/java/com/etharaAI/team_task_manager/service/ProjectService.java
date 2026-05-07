package com.etharaAI.team_task_manager.service;

import com.etharaAI.team_task_manager.dto.ProjectCreationDTO;
import com.etharaAI.team_task_manager.entity.Project;
import com.etharaAI.team_task_manager.entity.Users;
import com.etharaAI.team_task_manager.repository.ProjectRepository;
import com.etharaAI.team_task_manager.repository.UsersRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final ModelMapper modelMapper;
    private final UsersRepository usersRepository;

    //1.Create a project
    public Long createProject(ProjectCreationDTO projectCreationDTO){
        Project project = new Project();
        List<Long> memberIds = projectCreationDTO.getMembers().stream().map(Users::getId).toList();
        List<Users> users = usersRepository.findAllById(memberIds);
        if(users.size()!= memberIds.size()){
            throw new UsernameNotFoundException("Incorrect member(s) found, Please enter valid members");
        }
        modelMapper.map(projectCreationDTO, project);



    }
}
