package com.health.usercenter.user.service;

import com.health.common.exception.BusinessException;
import com.health.usercenter.user.dto.CreateStaffRequest;
import com.health.usercenter.user.dto.StaffDTO;
import com.health.usercenter.user.dto.UpdateStaffRequest;
import com.health.usercenter.user.entity.UserDepartment;
import com.health.usercenter.user.entity.Staff;
import com.health.usercenter.user.repository.DepartmentRepository;
import com.health.usercenter.user.repository.StaffRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 员工服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class StaffService {

    private final StaffRepository staffRepository;
    private final DepartmentRepository departmentRepository;

    /**
     * 创建员工
     */
    @Transactional
    public StaffDTO createStaff(CreateStaffRequest request) {
        if (staffRepository.existsByEmployeeNo(request.getEmployeeNo())) {
            throw new BusinessException("工号已存在: " + request.getEmployeeNo());
        }

        if (request.getDepartmentId() != null) {
            if (!departmentRepository.existsById(request.getDepartmentId())) {
                throw new BusinessException("所属科室不存在");
            }
        }

        Staff staff = new Staff();
        staff.setEmployeeNo(request.getEmployeeNo());
        staff.setName(request.getName());
        staff.setDepartmentId(request.getDepartmentId());
        staff.setPosition(request.getPosition());
        staff.setTitle(request.getTitle());
        staff.setPhone(request.getPhone());
        staff.setEmail(request.getEmail());
        staff.setGender(request.getGender());
        staff.setIsActive(request.getIsActive() != null ? request.getIsActive() : 1);
        staff.setIsSystem(0);
        staff.setCreatedAt(LocalDateTime.now());

        staffRepository.save(staff);

        log.info("员工创建成功: id={}, employeeNo={}, name={}", staff.getId(), staff.getEmployeeNo(), staff.getName());

        return convertToDTO(staff);
    }

    /**
     * 根据ID获取员工
     */
    public StaffDTO getStaffById(Long id) {
        Staff staff = staffRepository.findById(id)
                .orElseThrow(() -> new BusinessException("员工不存在"));
        return convertToDTO(staff);
    }

    /**
     * 获取所有员工
     */
    public List<StaffDTO> getAllStaff() {
        return staffRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * 获取在职员工列表
     */
    public List<StaffDTO> getActiveStaff() {
        return staffRepository.findByIsActive(1).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * 分页查询员工
     */
    public Page<StaffDTO> getStaff(Pageable pageable) {
        return staffRepository.findAll(pageable)
                .map(this::convertToDTO);
    }

    /**
     * 条件查询员工
     */
    public Page<StaffDTO> searchStaff(Specification<Staff> spec, Pageable pageable) {
        return staffRepository.findAll(spec, pageable)
                .map(this::convertToDTO);
    }

    /**
     * 根据科室获取员工
     */
    public List<StaffDTO> getStaffByDepartment(Long departmentId) {
        return staffRepository.findByDepartmentId(departmentId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * 根据科室获取在职员工
     */
    public List<StaffDTO> getActiveStaffByDepartment(Long departmentId) {
        return staffRepository.findByDepartmentIdAndIsActive(departmentId, 1).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * 更新员工
     */
    @Transactional
    public StaffDTO updateStaff(Long id, UpdateStaffRequest request) {
        Staff staff = staffRepository.findById(id)
                .orElseThrow(() -> new BusinessException("员工不存在"));

        if (staff.getIsSystem() == 1) {
            throw new BusinessException("系统内置员工不允许修改");
        }

        if (request.getDepartmentId() != null) {
            if (!departmentRepository.existsById(request.getDepartmentId())) {
                throw new BusinessException("所属科室不存在");
            }
            staff.setDepartmentId(request.getDepartmentId());
        }
        if (request.getPosition() != null) {
            staff.setPosition(request.getPosition());
        }
        if (request.getTitle() != null) {
            staff.setTitle(request.getTitle());
        }
        if (request.getPhone() != null) {
            staff.setPhone(request.getPhone());
        }
        if (request.getEmail() != null) {
            staff.setEmail(request.getEmail());
        }
        if (request.getGender() != null) {
            staff.setGender(request.getGender());
        }
        if (request.getIsActive() != null) {
            staff.setIsActive(request.getIsActive());
        }
        staff.setUpdatedAt(LocalDateTime.now());

        staffRepository.save(staff);

        log.info("员工更新成功: id={}", id);

        return convertToDTO(staff);
    }

    /**
     * 删除员工
     */
    @Transactional
    public void deleteStaff(Long id) {
        Staff staff = staffRepository.findById(id)
                .orElseThrow(() -> new BusinessException("员工不存在"));

        if (staff.getIsSystem() == 1) {
            throw new BusinessException("系统内置员工不允许删除");
        }

        staffRepository.deleteById(id);

        log.info("员工删除成功: id={}", id);
    }

    /**
     * 转换为DTO
     */
    private StaffDTO convertToDTO(Staff staff) {
        StaffDTO dto = new StaffDTO();
        dto.setId(staff.getId());
        dto.setEmployeeNo(staff.getEmployeeNo());
        dto.setName(staff.getName());
        dto.setDepartmentId(staff.getDepartmentId());
        dto.setPosition(staff.getPosition());
        dto.setTitle(staff.getTitle());
        dto.setPhone(staff.getPhone());
        dto.setEmail(staff.getEmail());
        dto.setGender(staff.getGender());
        dto.setIsActive(staff.getIsActive());
        dto.setIsSystem(staff.getIsSystem());
        dto.setCreatedAt(staff.getCreatedAt());
        dto.setUpdatedAt(staff.getUpdatedAt());

        if (staff.getDepartmentId() != null) {
            departmentRepository.findById(staff.getDepartmentId())
                    .ifPresent(dept -> dto.setDepartmentName(dept.getName()));
        }

        return dto;
    }
}

