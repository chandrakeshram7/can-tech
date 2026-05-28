package com.etharaAI.team_task_manager.config;

import com.etharaAI.team_task_manager.dto.AttachmentDTO;
import com.etharaAI.team_task_manager.entity.TicketAttachment;
import org.modelmapper.ModelMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ModelMapperConfig {

    @Bean
    public ModelMapper modelMapper() {
        ModelMapper mapper = new ModelMapper();

        // Establish uniform metadata translation mappings to supply files data safely to your UI layout
        mapper.typeMap(TicketAttachment.class, AttachmentDTO.class).addMappings(m -> {
            m.map(TicketAttachment::getId, AttachmentDTO::setId);
            m.map(TicketAttachment::getFileName, AttachmentDTO::setFileName);
            m.map(TicketAttachment::getFileType, AttachmentDTO::setFileType);
        });

        return mapper;
    }
}
