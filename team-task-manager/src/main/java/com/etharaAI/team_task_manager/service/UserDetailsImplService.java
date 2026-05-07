package com.etharaAI.team_task_manager.service;

import com.etharaAI.team_task_manager.dto.UpdateRequestDTO;
import com.etharaAI.team_task_manager.dto.UserDTO;
import com.etharaAI.team_task_manager.entity.Users;
import com.etharaAI.team_task_manager.enums.Role;
import com.etharaAI.team_task_manager.exception.AccessDeniedException2;
import com.etharaAI.team_task_manager.repository.UsersRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserDetailsImplService implements UserDetailsService {

    private final UsersRepository usersRepository;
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

        if(updateRequestDTO.getProject()!=null){
            user.setProject(updateRequestDTO.getProject());
        }

        if(updateRequestDTO.getTasks() != null){
            user.setTasks(updateRequestDTO.getTasks());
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
