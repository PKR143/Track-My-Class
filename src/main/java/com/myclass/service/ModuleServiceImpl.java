package com.myclass.service;

import com.myclass.dto.ModuleRequest;
import com.myclass.dto.ModuleResponse;
import com.myclass.dto.SubjectWithModulesResponse;
import com.myclass.entity.ModuleEntity;
import com.myclass.entity.SubjectEntity;
import com.myclass.exception.StudentException;
import com.myclass.repository.ModuleRepo;
import com.myclass.repository.SubjectRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@Slf4j
public class ModuleServiceImpl implements ModuleService{

    @Autowired
    ModuleRepo moduleRepo;

    @Autowired
    SubjectRepository subjectRepo;

    @Override
    public ModuleResponse addModule(ModuleRequest request) {

      log.info("Processing add module request: {}",request);
        SubjectEntity subject = subjectRepo.findBySubjectCode(request.getSubjectCode())
                .orElseThrow(()->new StudentException("-1","Subject not Exists!"));
        log.info("subject fetched from DB: {}",subject);
        Optional<ModuleEntity> moduleOpt = moduleRepo.findByModuleNumberAndSubjectCode(request.getModuleNumber(), request.getSubjectCode());
        if(moduleOpt.isPresent()){
            log.info("Duplicate request found while adding module:{} ",request);
            throw new StudentException("-1","Module already exists!!");
        }
        ModuleEntity module = mapToModuleEntity(request, subject);
        module = moduleRepo.save(module);
        log.info("Module inserted successfully: {}",module);
        return mapToModuleResponse(module);

    }

    private ModuleResponse mapToModuleResponse(ModuleEntity module) {
        return ModuleResponse.builder()
                .moduleName(module.getModuleName())
                .moduleNumber(module.getModuleNumber())
                .semester(module.getSemester())
                .subjectName(module.getSubject().getSubjectName())
                .build();
    }

    private ModuleEntity mapToModuleEntity(ModuleRequest request, SubjectEntity subject) {
        return ModuleEntity.builder()
                .moduleName(request.getModuleName())
                .moduleNumber(request.getModuleNumber())
                .contents(request.getContents())
                .semester(request.getSemester())
                .numberOfPeriods(request.getNumberOfPeriods())
                .subject(subject)
                .subjectCode(subject.getSubjectCode())
                .build();
    }

    @Override
    public Page<ModuleEntity> getAllModules(int page, int size, String sortBy, String orderBy) {
        return null;
    }

    @Override
    public Boolean deleteModule(String subjectCode, Integer moduleNumber) {
        return null;
    }


    @Override
    public ModuleResponse updateModule(ModuleRequest request){
        log.info("Processing module update request: {}",request);
        ModuleEntity existModule = moduleRepo.findByModuleNumberAndSubjectCode(request.getModuleNumber(), request.getSubjectCode())
                .orElseThrow(()->new StudentException("-1","Module not exists!!!"));
        log.info("Existing module fetched: {}",existModule);

        existModule.setModuleName(request.getModuleName());
        existModule.setContents(request.getContents());
        existModule.setNumberOfPeriods(request.getNumberOfPeriods());
        existModule.setModuleNumber(request.getModuleNumber());
        moduleRepo.save(existModule);
        log.info("Module updated successfully: {}",existModule);
        return mapToModuleResponse(existModule);
    }
}
