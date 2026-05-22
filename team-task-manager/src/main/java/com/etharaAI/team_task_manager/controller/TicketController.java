package com.etharaAI.team_task_manager.controller;

import com.etharaAI.team_task_manager.advices.APIResponse;
import com.etharaAI.team_task_manager.dto.TicketAssignmentDTO;
import com.etharaAI.team_task_manager.dto.TicketDTO;
import com.etharaAI.team_task_manager.dto.TicketResolutionDTO;
import com.etharaAI.team_task_manager.enums.TicketStatus;
import com.etharaAI.team_task_manager.service.TicketMailService;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.Response;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/tickets")
@RequiredArgsConstructor
public class TicketController {

    private final TicketMailService ticketMailService;

    @GetMapping("/get/ticket/{ticketNumber}")
    public ResponseEntity<APIResponse<TicketDTO>> getTicketByTicketNumber(@PathVariable  String ticketNumber){
        return new ResponseEntity<>(new APIResponse<>(ticketMailService.getTicketInfo(ticketNumber)), HttpStatus.OK);
    }

    @PutMapping("/assign")
    public ResponseEntity<APIResponse<Map<String, String>>> assignTicket(@RequestBody TicketAssignmentDTO ticketAssignmentDTO) throws Exception{
        return new ResponseEntity<>(new APIResponse<>(ticketMailService.assignTicket(ticketAssignmentDTO)), HttpStatus.OK);
    }

    @PutMapping("/resolve")
    public ResponseEntity<APIResponse<Map<String, String>>> resolveTicket(@RequestBody TicketResolutionDTO ticketResolutionDTO) throws Exception{
        return new ResponseEntity<>(new APIResponse<>(ticketMailService.resolveTicket(ticketResolutionDTO)),HttpStatus.OK);
    }

    @GetMapping("/get/project/{projectId}")
    public ResponseEntity<APIResponse<List<TicketDTO>>> getTicketsFromProject(@PathVariable Long projectId){
        return ResponseEntity.ok(new APIResponse<>(ticketMailService.getTicketWithProject(projectId)));
    }

    @GetMapping("/get_status/{status}")
    public ResponseEntity<APIResponse<List<TicketDTO>>> getTicketsFromProject(@PathVariable TicketStatus status){
        return ResponseEntity.ok(new APIResponse<>(ticketMailService.getTicketWithStatus(status)));
    }

    @GetMapping("/get_assigned/{email}")
    public ResponseEntity<APIResponse<List<TicketDTO>>> getTicketsFromProject(@PathVariable String email){
        return ResponseEntity.ok(new APIResponse<>(ticketMailService.getTicketByAssignedMember(email)));
    }

    @GetMapping("/all")
    public ResponseEntity<
            APIResponse<List<TicketDTO>>
            > getAllTickets(){

        return ResponseEntity.ok(
                new APIResponse<>(
                        ticketMailService
                                .getAllTickets()
                )
        );
    }

    @PutMapping("/archive/{ticketNumber}")
    public ResponseEntity<
            APIResponse<Map<String, String>>
            > archiveTicket(
            @PathVariable String ticketNumber
    ) {

        return ResponseEntity.ok(
                new APIResponse<>(
                        ticketMailService
                                .archiveTicket(ticketNumber)
                )
        );
    }

}
