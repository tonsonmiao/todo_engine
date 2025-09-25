package com.sleekflow.todoengine.database.entity;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * TodoItem entity unit tests
 */
class TodoItemTest {

    @Test
    void builder_ShouldCreateTodoItem_WhenAllFieldsProvided() {
        // Given
        Long id = 1L;
        Long todoListId = 1L;
        TodoItem.TodoStatus status = TodoItem.TodoStatus.IN_PROGRESS;
        TodoItem.Priority priority = TodoItem.Priority.HIGH;
        Long assigneeId = 1L;
        Long createdById = 1L;

        // When
        TodoItem todoItem = TodoItem.builder()
                .id(id)
                .todoListId(todoListId)
                .status(status)
                .priority(priority)
                .assigneeId(assigneeId)
                .createdBy(createdById)
                .build();

        // Then
        assertEquals(id, todoItem.getId());
        assertEquals(todoListId, todoItem.getTodoListId());
        assertEquals(status, todoItem.getStatus());
        assertEquals(priority, todoItem.getPriority());
        assertEquals(assigneeId, todoItem.getAssigneeId());
        assertEquals(createdById, todoItem.getCreatedBy());
    }

    @Test
    void builder_ShouldCreateTodoItem_WhenOnlyRequiredFieldsProvided() {
        // Given
        Long todoListId = 1L;

        // When
        TodoItem todoItem = TodoItem.builder()
                .todoListId(todoListId)
                .build();

        // Then
        assertEquals(todoListId, todoItem.getTodoListId());
        assertNull(todoItem.getId());
        assertEquals(TodoItem.TodoStatus.NOT_STARTED, todoItem.getStatus());
        assertEquals(TodoItem.Priority.MEDIUM, todoItem.getPriority());
        assertNull(todoItem.getAssigneeId());
        assertNull(todoItem.getCreatedBy());
    }

    @Test
    void builder_ShouldSetDefaultValues_WhenNotSpecified() {
        // When
        TodoItem todoItem = TodoItem.builder()
                .todoListId(1L)
                .build();

        // Then
        assertEquals(TodoItem.TodoStatus.NOT_STARTED, todoItem.getStatus());
        assertEquals(TodoItem.Priority.MEDIUM, todoItem.getPriority());
    }

    @Test
    void setterAndGetter_ShouldWorkCorrectly_WhenFieldsSet() {
        // Given
        TodoItem todoItem = new TodoItem();
        Long id = 1L;
        Long todoListId = 1L;
        TodoItem.TodoStatus status = TodoItem.TodoStatus.COMPLETED;
        TodoItem.Priority priority = TodoItem.Priority.URGENT;
        Long assigneeId = 1L;
        Long createdById = 1L;

        // When
        todoItem.setId(id);
        todoItem.setTodoListId(todoListId);
        todoItem.setStatus(status);
        todoItem.setPriority(priority);
        todoItem.setAssigneeId(assigneeId);
        todoItem.setCreatedBy(createdById);

        // Then
        assertEquals(id, todoItem.getId());
        assertEquals(todoListId, todoItem.getTodoListId());
        assertEquals(status, todoItem.getStatus());
        assertEquals(priority, todoItem.getPriority());
        assertEquals(assigneeId, todoItem.getAssigneeId());
        assertEquals(createdById, todoItem.getCreatedBy());
    }

    @Test
    void todoStatus_ShouldHaveCorrectValues() {
        // Then
        assertEquals("NOT_STARTED", TodoItem.TodoStatus.NOT_STARTED.name());
        assertEquals("IN_PROGRESS", TodoItem.TodoStatus.IN_PROGRESS.name());
        assertEquals("COMPLETED", TodoItem.TodoStatus.COMPLETED.name());
        assertEquals("CANCELLED", TodoItem.TodoStatus.CANCELLED.name());
    }

    @Test
    void priority_ShouldHaveCorrectValues() {
        // Then
        assertEquals("LOW", TodoItem.Priority.LOW.name());
        assertEquals("MEDIUM", TodoItem.Priority.MEDIUM.name());
        assertEquals("HIGH", TodoItem.Priority.HIGH.name());
        assertEquals("URGENT", TodoItem.Priority.URGENT.name());
    }

    @Test
    void equalsAndHashCode_ShouldWorkCorrectly_WhenSameFields() {
        // Given
        TodoItem todoItem1 = TodoItem.builder()
                .id(1L)
                .todoListId(1L)
                .build();

        TodoItem todoItem2 = TodoItem.builder()
                .id(1L)
                .todoListId(1L)
                .build();

        // Then
        assertEquals(todoItem1, todoItem2);
        assertEquals(todoItem1.hashCode(), todoItem2.hashCode());
    }

    @Test
    void equalsAndHashCode_ShouldWorkCorrectly_WhenDifferentFields() {
        // Given
        TodoItem todoItem1 = TodoItem.builder()
                .id(1L)
                .todoListId(1L)
                .build();

        TodoItem todoItem2 = TodoItem.builder()
                .id(2L)
                .todoListId(2L)
                .build();

        // Then
        assertNotEquals(todoItem1, todoItem2);
        assertNotEquals(todoItem1.hashCode(), todoItem2.hashCode());
    }
}
