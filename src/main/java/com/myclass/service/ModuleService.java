package com.myclass.service;

import com.myclass.dto.ModuleRequest;
import com.myclass.dto.ModuleResponse;
import com.myclass.dto.SubjectWithModulesResponse;
import com.myclass.entity.ModuleEntity;
import org.springframework.data.domain.Page;

public interface ModuleService {
    ModuleResponse addModule(ModuleRequest request);
    Page<ModuleEntity> getAllModules(int page, int size, String sortBy, String orderBy);
    ModuleResponse updateModule(ModuleRequest r);
    Boolean deleteModule(String subjectCode, Integer moduleNumber);



}
