package com.etharaAI.team_task_manager.service;

import com.etharaAI.team_task_manager.dto.MemberDTO;
import com.etharaAI.team_task_manager.dto.ProjectCreationDTO;
import com.etharaAI.team_task_manager.dto.ProjectDTO;
import com.etharaAI.team_task_manager.dto.ProjectDropdownDTO;
import com.etharaAI.team_task_manager.entity.Project;
import com.etharaAI.team_task_manager.entity.Ticket;
import com.etharaAI.team_task_manager.entity.Users;
import com.etharaAI.team_task_manager.enums.ProjectStatus;
import com.etharaAI.team_task_manager.exception.InvalidManagerAssignmentException;
import com.etharaAI.team_task_manager.exception.ProjectNotFoundException;
import com.etharaAI.team_task_manager.repository.ProjectRepository;
import com.etharaAI.team_task_manager.repository.TicketRepository;
import com.etharaAI.team_task_manager.repository.UsersRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final ModelMapper modelMapper;
    private final UsersRepository usersRepository;
    private final TicketRepository ticketRepository;

    //1.Create a project
    @Transactional
    public Long createProject(ProjectCreationDTO projectCreationDTO){
        Project project = new Project();
        List<Users> users = usersRepository.findAllById(projectCreationDTO.getMemberIds());
        if(users.size()!= projectCreationDTO.getMemberIds().size()){
            throw new UsernameNotFoundException("Incorrect member(s) found, Please enter valid members");
        }
        project.setProjectName(projectCreationDTO.getProjectName());
        project.setCost(projectCreationDTO.getCost());
        project.setStartDate(projectCreationDTO.getStartDate());
        project.setEndDate(projectCreationDTO.getEndDate());
        Users user= usersRepository.findByUsername(projectCreationDTO.getManager()).orElse(null);
        if(user == null){
            throw new UsernameNotFoundException("Manager not found, Please try again");
        }
        if(!user.getRole().name().equals("MANAGER")){
            throw new InvalidManagerAssignmentException("Employee is not manager, Please try again");
        }

        project.setManager(projectCreationDTO.getManager());
        Project newProject = projectRepository.save(project);
        System.out.println("I am not executed");
        user.setProject(newProject);
        for(Users user1 : users){
            user1.setProject(newProject);
        }
        return newProject.getId();
    }


    //2.Delete a project
    @Transactional
    public Map<String, String> deleteProject(Long id){
        Project project = projectRepository.findById(id).orElseThrow(() -> new ProjectNotFoundException("Project with id "+ id+" not found"));

        List<Users> members = usersRepository.findByProject(project);
        for(Users member : members){
            member.setProject(null);
            member.getTickets().clear();
        }

        List<Ticket> tickets = ticketRepository.findByProject(project);

        for(Ticket ticket : tickets){
            ticket.setAssignedMember(null);
        }

        ticketRepository.deleteAll(tickets);

        projectRepository.delete(project);

        return Map.of("project-deletion", "success");

    }

    //3.Add members
    @Transactional
    public Map<String, String> addMember(Long id, List<Long> memberIds) {
        Project project = projectRepository.findById(id).orElseThrow(() -> new ProjectNotFoundException("Project with id " + id + " not found"));

        List<Users> newMembers = usersRepository.findAllById(memberIds);

        if (memberIds.size() != newMembers.size()) {
            throw new UsernameNotFoundException("Incorrect or unregistered users found, Please try again");
        }

        for (Users member : newMembers) {
            member.setProject(project);
        }
        if(project.getMembers() == null){
            project.setMembers(new ArrayList<>());
            if(project.getMembers().isEmpty()){
                project.getMembers().addAll(newMembers);
            }
        }
        else {
            project.getMembers().addAll(newMembers);
        }

        usersRepository.saveAll(newMembers);
        return Map.of("members-added", "success");
    }

    //3.Add members
    @Transactional
    public Map<String, String> removeMember(Long id, List<Long> memberIds) {
        Project project = projectRepository.findById(id).orElseThrow(() -> new ProjectNotFoundException("Project with id " + id + " not found"));

        List<Users> members = usersRepository.findAllById(memberIds);
        if (!project.getMembers().containsAll(members)) {
            throw new UsernameNotFoundException("Member(s) provided are incorrect, Please try again ");
        }

        for (Users member : members) {
            member.setProject(null);
            member.getTickets().clear();
        }

        project.getMembers().removeAll(members);
        projectRepository.save(project);
        usersRepository.saveAll(members);

        return Map.of("members-removed", "success");
    }

    public ProjectDTO getProjectById(Long id){
        Project project = projectRepository.findById(id).orElseThrow(() -> new ProjectNotFoundException("Project with id " + id + " not found"));

        ProjectDTO projectDTO = modelMapper.map(project, ProjectDTO.class);
        List<MemberDTO> memberDTOS = new ArrayList<>();
        int k = 0;
        for(Users user : project.getMembers()){
            MemberDTO member = new MemberDTO();
            member.setRole(project.getMembers().get(k).getRole());
            member.setUsername(project.getMembers().get(k).getUsername()) ;
            k++;
            memberDTOS.add(member);
        }

        projectDTO.setMembers(memberDTOS);
        return projectDTO;
    }

    public List<ProjectDTO> getProjectByStartDate(LocalDate startDate){
        return projectRepository.findByStartDate(startDate).stream().map(project -> modelMapper.map(project, ProjectDTO.class)).toList();
    }

    public List<ProjectDTO> getProjectByEndDate(LocalDate endDate){
        return projectRepository.findByEndDate(endDate).stream().map(project -> modelMapper.map(project, ProjectDTO.class)).toList();
    }

    public List<ProjectDTO> getProjectByStatus(ProjectStatus projectStatus){
        return projectRepository.findByProjectStatus(projectStatus.name()).stream().map(project -> modelMapper.map(project, ProjectDTO.class)).toList();
    }

    public ProjectDTO getProjectByName(String projectName){
        Project project = projectRepository.findByProjectName(projectName).orElseThrow(() -> new ProjectNotFoundException("Project with name " + projectName + " not found"));
        return modelMapper.map(project, ProjectDTO.class);
    }


    public List<ProjectDropdownDTO> getAllProjectNames(){
        List<Project> projects = projectRepository.findAll();
        return projects.stream()
                .map(project -> new ProjectDropdownDTO(project.getId(), project.getProjectName()))
                .toList();
    }






}
