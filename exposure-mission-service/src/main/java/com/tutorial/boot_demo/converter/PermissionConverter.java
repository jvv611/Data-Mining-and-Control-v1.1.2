package com.tutorial.boot_demo.converter;

import com.tutorial.boot_demo.dto.PermissionDTO;
import com.tutorial.boot_demo.model.PermissionChangeRequest;
import com.tutorial.boot_demo.service.PermissionChangeRequestService;
import com.tutorial.boot_demo.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Component
public class PermissionConverter {

    @Autowired
    private PermissionChangeRequestService permissionChangeRequestService;

    @Autowired
    private UserService userService;

    public List<PermissionDTO> convertPermissionDTO() {
        List<PermissionChangeRequest> permissionChangeRequests = permissionChangeRequestService.findPendingRequests();

        return permissionChangeRequests.stream().map(permissionChangeRequest -> {
            PermissionDTO dto = new PermissionDTO(permissionChangeRequest);


            String userNameForUserId = getUserNameById(permissionChangeRequest.getUserId());
            String userNameForRequestedBy = getUserNameById(permissionChangeRequest.getRequestedBy());
            String userNameForConfirmedBy = permissionChangeRequest.getConfirmedBy() != null ? getUserNameById(permissionChangeRequest.getConfirmedBy()) : null;

            // Set the userName values in the DTO
            dto.setId(permissionChangeRequest.getId());
            if(Objects.equals(permissionChangeRequest.getPermissionType(), "用户注册")){
                dto.setUserName(permissionChangeRequest.getUserName());
            }else {
                dto.setUserName(userNameForUserId);
            }
            dto.setRequestName(userNameForRequestedBy);
            dto.setConfirmName(userNameForConfirmedBy);
            dto.setStatus(permissionChangeRequest.getStatus());
            dto.setPermissionType(permissionChangeRequest.getPermissionType());
            dto.setConfirmDate(permissionChangeRequest.getConfirmDate());
            dto.setRequestDate(permissionChangeRequest.getRequestDate());
            dto.setNewPermission( "1".equals(permissionChangeRequest.getNewPermission()) ? "允许" : "0".equals(permissionChangeRequest.getNewPermission()) ? "禁止" : permissionChangeRequest.getNewPermission());

            return dto;
        }).collect(Collectors.toList());
    }

    public List<PermissionDTO> convertPermissionDTOTop5() {
        List<PermissionChangeRequest> permissionChangeRequests = permissionChangeRequestService.findRequestsByRequestdateTop5();

        return permissionChangeRequests.stream().map(permissionChangeRequest -> {
            PermissionDTO dto = new PermissionDTO(permissionChangeRequest);

            String userNameForUserId = getUserNameById(permissionChangeRequest.getUserId());
            String userNameForRequestedBy = getUserNameById(permissionChangeRequest.getRequestedBy());
            String userNameForConfirmedBy = permissionChangeRequest.getConfirmedBy() != null ? getUserNameById(permissionChangeRequest.getConfirmedBy()) : null;

            // Set the userName values in the DTO
            dto.setId(permissionChangeRequest.getId());
            dto.setUserName(userNameForUserId);
            dto.setRequestName(userNameForRequestedBy);
            dto.setConfirmName(userNameForConfirmedBy);
            if(permissionChangeRequest.getStatus()=="APPROVED"){
                dto.setStatus("已通过");
            }else if(permissionChangeRequest.getStatus() == "REJECTED"){
                dto.setStatus("未通过");
            }else{
                dto.setStatus("待审核");
            }

            dto.setPermissionType(permissionChangeRequest.getPermissionType());
            dto.setConfirmDate(permissionChangeRequest.getConfirmDate());
            dto.setRequestDate(permissionChangeRequest.getRequestDate());

            // Handle newPermission value (1: "允许", 0: "禁止")
            String newPermissionValue = "1".equals(permissionChangeRequest.getNewPermission()) ? "允许" :
                    "0".equals(permissionChangeRequest.getNewPermission()) ? "禁止" :
                            permissionChangeRequest.getNewPermission();
            dto.setNewPermission(newPermissionValue);

            // Handle permissionType specific values
            if ("模板".equals(permissionChangeRequest.getPermissionType())) {
                if ("允许".equals(newPermissionValue)) {
                    dto.setNewPermission("允许查看他人模板");
                } else if ("禁止".equals(newPermissionValue)) {
                    dto.setNewPermission("禁止查看他人模板");
                }
            } else if ("白名单".equals(permissionChangeRequest.getPermissionType())) {
                if ("允许".equals(newPermissionValue)) {
                    dto.setNewPermission("允许");
                } else if ("禁止".equals(newPermissionValue)) {
                    dto.setNewPermission("禁止");
                }
            } else if ("告警".equals(permissionChangeRequest.getPermissionType())) {
                if ("允许".equals(newPermissionValue)) {
                    dto.setNewPermission("允许查看所有警告");
                } else if ("禁止".equals(newPermissionValue)) {
                    dto.setNewPermission("仅查看在自身警告");
                }
            }

            return dto;
        }).collect(Collectors.toList());
    }

    public List<PermissionDTO> convertPermissionDTOByRequestdate() {
        List<PermissionChangeRequest> permissionChangeRequests = permissionChangeRequestService.findAllByRequestdate();

        return permissionChangeRequests.stream().map(permissionChangeRequest -> {
            PermissionDTO dto = new PermissionDTO(permissionChangeRequest);

            String userNameForUserId = getUserNameById(permissionChangeRequest.getUserId());
            String userNameForRequestedBy = getUserNameById(permissionChangeRequest.getRequestedBy());
            String userNameForConfirmedBy = permissionChangeRequest.getConfirmedBy() != null ? getUserNameById(permissionChangeRequest.getConfirmedBy()) : null;

            // Set the userName values in the DTO
            dto.setId(permissionChangeRequest.getId());
            dto.setUserName(userNameForUserId);
            dto.setRequestName(userNameForRequestedBy);
            dto.setConfirmName(userNameForConfirmedBy);
            if(permissionChangeRequest.getStatus()=="APPROVED"){
                dto.setStatus("已通过");
            }else if(permissionChangeRequest.getStatus() == "REJECTED"){
                dto.setStatus("未通过");
            }else{
                dto.setStatus("待审核");
            }

            dto.setPermissionType(permissionChangeRequest.getPermissionType());
            dto.setConfirmDate(permissionChangeRequest.getConfirmDate());
            dto.setRequestDate(permissionChangeRequest.getRequestDate());

            // Handle newPermission value (1: "允许", 0: "禁止")
            String newPermissionValue = "1".equals(permissionChangeRequest.getNewPermission()) ? "允许" :
                    "0".equals(permissionChangeRequest.getNewPermission()) ? "禁止" :
                            permissionChangeRequest.getNewPermission();
            dto.setNewPermission(newPermissionValue);

            // Handle permissionType specific values
            if ("模板".equals(permissionChangeRequest.getPermissionType())) {
                if ("允许".equals(newPermissionValue)) {
                    dto.setNewPermission("允许查看他人模板");
                } else if ("禁止".equals(newPermissionValue)) {
                    dto.setNewPermission("禁止查看他人模板");
                }
            } else if ("白名单".equals(permissionChangeRequest.getPermissionType())) {
                if ("允许".equals(newPermissionValue)) {
                    dto.setNewPermission("允许");
                } else if ("禁止".equals(newPermissionValue)) {
                    dto.setNewPermission("禁止");
                }
            } else if ("告警".equals(permissionChangeRequest.getPermissionType())) {
                if ("允许".equals(newPermissionValue)) {
                    dto.setNewPermission("允许查看所有警告");
                } else if ("禁止".equals(newPermissionValue)) {
                    dto.setNewPermission("仅查看在自身警告");
                }
            }

            return dto;
        }).collect(Collectors.toList());
    }



    private String getUserNameById(Integer userId) {
        if (userId != null) {
            return userService.findUserNameById(Long.valueOf(userId));
        }else {
            return null;
        }
    }
}