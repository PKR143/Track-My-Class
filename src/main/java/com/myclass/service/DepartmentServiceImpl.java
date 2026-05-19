package com.myclass.service;

import com.myclass.dto.DepartmentCreateRequest;
import com.myclass.dto.DepartmentResponse;
import com.myclass.dto.DepartmentUpdateRequest;
import com.myclass.entity.DepartmentEntity;
import com.myclass.exception.StudentException;
import com.myclass.repository.DepartmentRepo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@Slf4j
public class DepartmentServiceImpl implements DepartmentService{


    @Autowired
    DepartmentRepo repo;

    @Override
    public DepartmentResponse createDepartment(DepartmentCreateRequest request) throws StudentException{
        log.info("{} Processing the department create request.",request.getDepartmentCode());
        DepartmentEntity departmentEntity = null;
        Optional<DepartmentEntity> optionalDepartment = Optional.empty();
        DepartmentResponse response = null;
        try{

            optionalDepartment = repo.findByDepartmentCode(request.getDepartmentCode());
            if(optionalDepartment.isPresent()){
                log.info("{} is already present with department code {}", request.getDepartmentName(), request.getDepartmentCode());
                throw new StudentException("DEP_002", "Department already exists,please try with different credentials.");
            }
            departmentEntity = DepartmentEntity.builder()
                    .departmentCode(request.getDepartmentCode())
                    .departmentName(request.getDepartmentName())
                    .hodName(request.getHodName())
                    .hodEmail(request.getHodEmail())
                    .hodContact(request.getHodContact())
                    .isActive(true)
                    .build();

           departmentEntity = repo.save(departmentEntity);
           log.info("{} Department created successfully, department id: {}",departmentEntity.getDepartmentName(), departmentEntity.getId());

           response = DepartmentResponse.builder()
                   .departmentId(departmentEntity.getId())
                   .departmentCode(departmentEntity.getDepartmentCode())
                   .departmentName(departmentEntity.getDepartmentName())
                   .hodName(departmentEntity.getHodName())
                   .build();
           return response;
        }catch(StudentException e){
            throw e;
        }catch(Exception e){
            log.info("Exception occurred while creating department");
            throw e;
        }

    }

    @Override
    public DepartmentResponse updateDepartment(DepartmentUpdateRequest request) throws StudentException{
        log.info("Updating department {}", request.getDepartmentCode());

        DepartmentEntity entity = repo.findByDepartmentCode(request.getDepartmentCode())
                .orElseThrow(() -> new StudentException("DEP_004", "Department not found."));
        if(!entity.getIsActive()){
            log.info("{} department is not active!!",request.getDepartmentCode());
            throw new StudentException("-1", "Unable to update department!!");
        }
        // Update only HOD details
        if(request.getHodName() != null) entity.setHodName(request.getHodName());
        if(request.getHodEmail() != null) entity.setHodEmail(request.getHodEmail());
        if(request.getHodContact() != null) entity.setHodContact(request.getHodContact());

        entity = repo.save(entity);

        return mapToDepartmentResponse(entity);
    }

    @Override
    public Page<DepartmentResponse> getAllDepartments(int page, int size, String sortBy, String orderBy) {
        log.info("Fetching departments from DB");
        Sort sort = orderBy.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<DepartmentEntity> departments = repo.findAll(pageable);
        return departments.map(this::mapToDepartmentResponse);
    }

    @Override
    public DepartmentResponse getDepartmentById(String code) throws StudentException{
        DepartmentEntity entity = repo.findByDepartmentCode(code)
                .orElseThrow(() -> new StudentException("DEP_005","Department not found."));
        if(!entity.getIsActive()){
            log.info("{} department is not active!!",code);
            throw new StudentException("-1", "Department not exists!!");
        }
        return mapToDepartmentResponse(entity);
    }

    @Override
    public boolean deleteDepartment(String code) throws StudentException{
        DepartmentEntity entity = repo.findByDepartmentCode(code)
                .orElseThrow(() -> new StudentException("DEP_006","Department not found."));

        repo.delete(entity);  // HARD DELETE — If you want soft delete, comment this and set isActive=false
        return true;
    }

    @Override
    public boolean deActivateDepartment(String code) throws StudentException {
        DepartmentEntity entity = repo.findByDepartmentCode(code)
                .orElseThrow(() -> new StudentException("DEP_007","Department not found."));
        if(!entity.getIsActive()){
            log.info("{}, department is already de-active.",code);
            throw new StudentException("-1","Department already suspended!!");
        }
        entity.setIsActive(false);
        repo.save(entity);

        return true;
    }

    @Override
    public boolean activateDepartment(String code) throws StudentException{
        DepartmentEntity entity = repo.findByDepartmentCode(code)
                .orElseThrow(() -> new StudentException("DEP_008","Department not found."));
        if(entity.getIsActive()){
            log.info("{}, department is already active.",code);
            throw new StudentException("-1","Department is already active!!");
        }
        entity.setIsActive(true);
        repo.save(entity);

        return true;
    }

    private DepartmentResponse mapToDepartmentResponse(DepartmentEntity entity){
        return DepartmentResponse.builder()
                .departmentId(entity.getId())
                .departmentName(entity.getDepartmentName())
                .departmentCode(entity.getDepartmentCode())
                .hodName(entity.getHodName())
                .isActive(entity.getIsActive())
                .build();
    }

}


//package com.myclass.service;
//
//import com.myclass.classUtils.CSE;
//import com.myclass.dto.GeneralResponse;
//import com.myclass.entity.DepartmentEntity;
//import com.myclass.repository.DepartmentRepo;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//import org.springframework.stereotype.Service;
//
//import java.util.List;
//
//@Service
//public class DepartmentService {
//
//    @Autowired
//    DepartmentRepo departmentRepo;
//
//    @Autowired
//    CoreService service;
//
//    private static final Logger logger = LoggerFactory.getLogger(DepartmentService.class);
//
//    public ResponseEntity<GeneralResponse> addDepartment() throws Exception{
//        logger.info("request for adding department");
//        DepartmentEntity department = new DepartmentEntity();
//        department.setDepartmentId(CSE.DEPARTMENT_ID);
//        department.setDepartmentName(CSE.DEPARTMENT_NAME);
//        department.setHod(CSE.HOD);
//
//        departmentRepo.save(department);
//        logger.info("department added");
//        logger.info("Department id: {}, Department Name: {}, HOD: {}", department.getDepartmentId(), department.getDepartmentName(), department.getHod());
//        return new ResponseEntity<>(service.prepareGeneralResponse("1","Departmeent Added successfully!"), HttpStatus.CREATED);
//    }
//
//    public List<DepartmentEntity> getAll(){
//        return departmentRepo.findAll();
//    }
//
//}
