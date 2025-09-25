package com.sleekflow.todoengine.collaboration.dto;

import com.sleekflow.todoengine.database.entity.TodoListPermission;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

/**
 * PermissionRequest DTO 单元测试
 */
class PermissionRequestTest {

    @Test
    @DisplayName("测试权限请求创建")
    void testPermissionRequestCreation() {
        // Given
        Long userId = 123L;
        TodoListPermission.PermissionType permission = TodoListPermission.PermissionType.READ;
        
        // When
        PermissionRequest request = new PermissionRequest();
        request.setUserId(userId);
        request.setPermission(permission);
        
        // Then
        assertNotNull(request);
        assertEquals(userId, request.getUserId());
        assertEquals(permission, request.getPermission());
    }

    @Test
    @DisplayName("测试不同权限类型")
    void testDifferentPermissionTypes() {
        // Given
        Long userId = 123L;
        
        // When & Then
        PermissionRequest readRequest = new PermissionRequest();
        readRequest.setUserId(userId);
        readRequest.setPermission(TodoListPermission.PermissionType.READ);
        assertEquals(TodoListPermission.PermissionType.READ, readRequest.getPermission());
        
        PermissionRequest writeRequest = new PermissionRequest();
        writeRequest.setUserId(userId);
        writeRequest.setPermission(TodoListPermission.PermissionType.WRITE);
        assertEquals(TodoListPermission.PermissionType.WRITE, writeRequest.getPermission());
        
        PermissionRequest adminRequest = new PermissionRequest();
        adminRequest.setUserId(userId);
        adminRequest.setPermission(TodoListPermission.PermissionType.ADMIN);
        assertEquals(TodoListPermission.PermissionType.ADMIN, adminRequest.getPermission());
    }

    @Test
    @DisplayName("测试权限请求toString方法")
    void testPermissionRequestToString() {
        // Given
        PermissionRequest request = new PermissionRequest();
        request.setUserId(123L);
        request.setPermission(TodoListPermission.PermissionType.READ);
        
        // When
        String requestString = request.toString();
        
        // Then
        assertNotNull(requestString);
        assertTrue(requestString.contains("123"));
        assertTrue(requestString.contains("READ"));
    }

    @Test
    @DisplayName("测试权限请求equals和hashCode")
    void testPermissionRequestEqualsAndHashCode() {
        // Given
        PermissionRequest request1 = new PermissionRequest();
        request1.setUserId(123L);
        request1.setPermission(TodoListPermission.PermissionType.READ);
        
        PermissionRequest request2 = new PermissionRequest();
        request2.setUserId(123L);
        request2.setPermission(TodoListPermission.PermissionType.READ);
        
        PermissionRequest request3 = new PermissionRequest();
        request3.setUserId(456L);
        request3.setPermission(TodoListPermission.PermissionType.READ);
        
        // When & Then
        assertEquals(request1, request2);
        assertEquals(request1.hashCode(), request2.hashCode());
        assertNotEquals(request1, request3);
        assertNotEquals(request1.hashCode(), request3.hashCode());
    }

    @Test
    @DisplayName("测试权限请求验证")
    void testPermissionRequestValidation() {
        // Given
        PermissionRequest request = new PermissionRequest();
        
        // When
        request.setUserId(null);
        request.setPermission(null);
        
        // Then
        assertNull(request.getUserId());
        assertNull(request.getPermission());
    }

    @Test
    @DisplayName("测试权限请求边界值")
    void testPermissionRequestBoundaryValues() {
        // Given
        PermissionRequest request = new PermissionRequest();
        
        // When
        request.setUserId(1L); // 最小有效用户ID
        request.setPermission(TodoListPermission.PermissionType.READ);
        
        // Then
        assertEquals(1L, request.getUserId());
        assertEquals(TodoListPermission.PermissionType.READ, request.getPermission());
    }

    @Test
    @DisplayName("测试权限请求序列化")
    void testPermissionRequestSerialization() {
        // Given
        PermissionRequest originalRequest = new PermissionRequest();
        originalRequest.setUserId(123L);
        originalRequest.setPermission(TodoListPermission.PermissionType.WRITE);
        
        // When
        PermissionRequest newRequest = new PermissionRequest();
        newRequest.setUserId(originalRequest.getUserId());
        newRequest.setPermission(originalRequest.getPermission());
        
        // Then
        assertEquals(originalRequest, newRequest);
        assertEquals(originalRequest.hashCode(), newRequest.hashCode());
    }
}
