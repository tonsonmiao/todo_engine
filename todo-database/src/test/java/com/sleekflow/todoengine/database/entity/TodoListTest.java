package com.sleekflow.todoengine.database.entity;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * TodoList entity unit tests
 */
class TodoListTest {

    @Test
    void builder_ShouldCreateTodoList_WhenAllFieldsProvided() {
        // Given
        Long id = 1L;
        String name = "Test List";
        String description = "Test Description";
        Long ownerId = 1L;
        TodoList.TodoListStatus status = TodoList.TodoListStatus.ACTIVE;
        Boolean isPublic = false;

        // When
        TodoList todoList = TodoList.builder()
                .id(id)
                .name(name)
                .description(description)
                .ownerId(ownerId)
                .status(status)
                .isPublic(isPublic)
                .build();

        // Then
        assertEquals(id, todoList.getId());
        assertEquals(name, todoList.getName());
        assertEquals(description, todoList.getDescription());
        assertEquals(ownerId, todoList.getOwnerId());
        assertEquals(status, todoList.getStatus());
        assertEquals(isPublic, todoList.getIsPublic());
    }

    @Test
    void builder_ShouldCreateTodoList_WhenOnlyRequiredFieldsProvided() {
        // Given
        String name = "Test List";

        // When
        TodoList todoList = TodoList.builder()
                .name(name)
                .build();

        // Then
        assertEquals(name, todoList.getName());
        assertNull(todoList.getId());
        assertNull(todoList.getDescription());
        assertNull(todoList.getOwnerId());
        assertEquals(TodoList.TodoListStatus.ACTIVE, todoList.getStatus());
        assertEquals(false, todoList.getIsPublic());
    }

    @Test
    void builder_ShouldSetDefaultValues_WhenNotSpecified() {
        // When
        TodoList todoList = TodoList.builder()
                .name("Test List")
                .build();

        // Then
        assertEquals(TodoList.TodoListStatus.ACTIVE, todoList.getStatus());
        assertEquals(false, todoList.getIsPublic());
    }

    @Test
    void setterAndGetter_ShouldWorkCorrectly_WhenFieldsSet() {
        // Given
        TodoList todoList = new TodoList();
        Long id = 1L;
        String name = "Test List";
        String description = "Test Description";
        Long ownerId = 1L;
        TodoList.TodoListStatus status = TodoList.TodoListStatus.ARCHIVED;
        Boolean isPublic = true;

        // When
        todoList.setId(id);
        todoList.setName(name);
        todoList.setDescription(description);
        todoList.setOwnerId(ownerId);
        todoList.setStatus(status);
        todoList.setIsPublic(isPublic);

        // Then
        assertEquals(id, todoList.getId());
        assertEquals(name, todoList.getName());
        assertEquals(description, todoList.getDescription());
        assertEquals(ownerId, todoList.getOwnerId());
        assertEquals(status, todoList.getStatus());
        assertEquals(isPublic, todoList.getIsPublic());
    }

    @Test
    void todoListStatus_ShouldHaveCorrectValues() {
        // Then
        assertEquals("ACTIVE", TodoList.TodoListStatus.ACTIVE.name());
        assertEquals("ARCHIVED", TodoList.TodoListStatus.ARCHIVED.name());
        assertEquals("DELETED", TodoList.TodoListStatus.DELETED.name());
    }

    @Test
    void equalsAndHashCode_ShouldWorkCorrectly_WhenSameFields() {
        // Given
        TodoList todoList1 = TodoList.builder()
                .id(1L)
                .name("Test List")
                .build();

        TodoList todoList2 = TodoList.builder()
                .id(1L)
                .name("Test List")
                .build();

        // Then
        assertEquals(todoList1, todoList2);
        assertEquals(todoList1.hashCode(), todoList2.hashCode());
    }

    @Test
    void equalsAndHashCode_ShouldWorkCorrectly_WhenDifferentFields() {
        // Given
        TodoList todoList1 = TodoList.builder()
                .id(1L)
                .name("Test List 1")
                .build();

        TodoList todoList2 = TodoList.builder()
                .id(2L)
                .name("Test List 2")
                .build();

        // Then
        assertNotEquals(todoList1, todoList2);
        assertNotEquals(todoList1.hashCode(), todoList2.hashCode());
    }
}
