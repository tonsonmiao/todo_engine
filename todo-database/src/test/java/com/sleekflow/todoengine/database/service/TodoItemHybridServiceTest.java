package com.sleekflow.todoengine.database.service;

import com.sleekflow.todoengine.database.document.TodoItemDetail;
import com.sleekflow.todoengine.database.entity.TodoItem;
import com.sleekflow.todoengine.database.mapper.TodoItemMapper;
import com.sleekflow.todoengine.database.repository.TodoItemDetailRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * TodoItemHybridService unit tests
 */
@ExtendWith(MockitoExtension.class)
class TodoItemHybridServiceTest {

    @Mock
    private TodoItemMapper todoItemMapper;

    @Mock
    private TodoItemDetailRepository todoItemDetailRepository;

    @InjectMocks
    private TodoItemHybridService todoItemHybridService;

    private TodoItem testTodoItem;
    private TodoItemDetail testDetail;

    @BeforeEach
    void setUp() {
        testTodoItem = TodoItem.builder()
                .id(1L)
                .todoListId(1L)
                .status(TodoItem.TodoStatus.NOT_STARTED)
                .priority(TodoItem.Priority.MEDIUM)
                .assigneeId(1L)
                .createdBy(1L)
                .build();

        testDetail = TodoItemDetail.builder()
                .id(1L)
                .content("Test content")
                .tags(Arrays.asList("test", "todo"))
                .customFields(java.util.Map.of("priority", "high"))
                .version(1)
                .build();
    }

    @Test
    void createTodoItem_ShouldCreateItemInBothStorages_WhenValidInput() {
        // Given
        when(todoItemMapper.insert(any(TodoItem.class))).thenReturn(1);
        when(todoItemDetailRepository.save(any(TodoItemDetail.class))).thenReturn(testDetail);

        // When
        TodoItem result = todoItemHybridService.createTodoItem(testTodoItem, testDetail);

        // Then
        assertNotNull(result);
        verify(todoItemMapper).insert(testTodoItem);
        verify(todoItemDetailRepository).save(any(TodoItemDetail.class));
    }

    @Test
    void createTodoItem_ShouldSetCorrectDetailProperties_WhenCreatingItem() {
        // Given
        when(todoItemMapper.insert(any(TodoItem.class))).thenReturn(1);
        when(todoItemDetailRepository.save(any(TodoItemDetail.class))).thenReturn(testDetail);

        // When
        todoItemHybridService.createTodoItem(testTodoItem, testDetail);

        // Then
        verify(todoItemDetailRepository).save(argThat(detail -> 
            detail.getId().equals(testTodoItem.getId()) &&
            detail.getVersion() == 1 &&
            detail.getCreatedAt() != null &&
            detail.getUpdatedAt() != null
        ));
    }

    @Test
    void getCompleteTodoItem_ShouldReturnCompleteItem_WhenBothExist() {
        // Given
        when(todoItemMapper.findById(1L)).thenReturn(Optional.of(testTodoItem));
        when(todoItemDetailRepository.findById(1L)).thenReturn(Optional.of(testDetail));

        // When
        Optional<TodoItemHybridService.TodoItemWithDetails> result = 
                todoItemHybridService.getCompleteTodoItem(1L);

        // Then
        assertTrue(result.isPresent());
        assertEquals(testTodoItem, result.get().getTodoItem());
        assertEquals(testDetail, result.get().getDetail());
    }

    @Test
    void getCompleteTodoItem_ShouldReturnItemWithNullDetail_WhenDetailNotExists() {
        // Given
        when(todoItemMapper.findById(1L)).thenReturn(Optional.of(testTodoItem));
        when(todoItemDetailRepository.findById(1L)).thenReturn(Optional.empty());

        // When
        Optional<TodoItemHybridService.TodoItemWithDetails> result = 
                todoItemHybridService.getCompleteTodoItem(1L);

        // Then
        assertTrue(result.isPresent());
        assertEquals(testTodoItem, result.get().getTodoItem());
        assertNull(result.get().getDetail());
    }

    @Test
    void getCompleteTodoItem_ShouldReturnEmpty_WhenTodoItemNotExists() {
        // Given
        when(todoItemMapper.findById(1L)).thenReturn(Optional.empty());

        // When
        Optional<TodoItemHybridService.TodoItemWithDetails> result = 
                todoItemHybridService.getCompleteTodoItem(1L);

        // Then
        assertFalse(result.isPresent());
    }

    @Test
    void updateTodoItem_ShouldUpdateItem_WhenValidInput() {
        // Given
        when(todoItemMapper.update(any(TodoItem.class))).thenReturn(1);

        // When
        TodoItem result = todoItemHybridService.updateTodoItem(testTodoItem);

        // Then
        assertNotNull(result);
        assertEquals(testTodoItem, result);
        verify(todoItemMapper).update(testTodoItem);
    }

    @Test
    void updateTodoItemDetail_ShouldUpdateDetail_WhenValidInput() {
        // Given
        when(todoItemDetailRepository.save(any(TodoItemDetail.class))).thenReturn(testDetail);

        // When
        TodoItemDetail result = todoItemHybridService.updateTodoItemDetail(testDetail);

        // Then
        assertNotNull(result);
        verify(todoItemDetailRepository).save(any(TodoItemDetail.class));
    }

    @Test
    void updateTodoItemDetail_ShouldIncrementVersion_WhenUpdatingDetail() {
        // Given
        testDetail.setVersion(1);
        when(todoItemDetailRepository.save(any(TodoItemDetail.class))).thenReturn(testDetail);

        // When
        todoItemHybridService.updateTodoItemDetail(testDetail);

        // Then
        verify(todoItemDetailRepository).save(argThat(detail -> 
            detail.getVersion() == 2 &&
            detail.getUpdatedAt() != null
        ));
    }

    @Test
    void updateTodoItemDetail_ShouldSetVersionToOne_WhenVersionIsNull() {
        // Given
        testDetail.setVersion(null);
        when(todoItemDetailRepository.save(any(TodoItemDetail.class))).thenReturn(testDetail);

        // When
        todoItemHybridService.updateTodoItemDetail(testDetail);

        // Then
        verify(todoItemDetailRepository).save(argThat(detail -> 
            detail.getVersion() == 1
        ));
    }

    @Test
    void updateCompleteTodoItem_ShouldUpdateBothStorages_WhenValidInput() {
        // Given
        when(todoItemMapper.update(any(TodoItem.class))).thenReturn(1);
        when(todoItemDetailRepository.save(any(TodoItemDetail.class))).thenReturn(testDetail);

        // When
        TodoItemHybridService.TodoItemWithDetails result = 
                todoItemHybridService.updateCompleteTodoItem(testTodoItem, testDetail);

        // Then
        assertNotNull(result);
        assertEquals(testTodoItem, result.getTodoItem());
        assertEquals(testDetail, result.getDetail());
        verify(todoItemMapper).update(testTodoItem);
        verify(todoItemDetailRepository).save(any(TodoItemDetail.class));
    }

    @Test
    void updateCompleteTodoItem_ShouldSetCorrectDetailProperties_WhenUpdating() {
        // Given
        when(todoItemMapper.update(any(TodoItem.class))).thenReturn(1);
        when(todoItemDetailRepository.save(any(TodoItemDetail.class))).thenReturn(testDetail);

        // When
        todoItemHybridService.updateCompleteTodoItem(testTodoItem, testDetail);

        // Then
        verify(todoItemDetailRepository).save(argThat(detail -> 
            detail.getId().equals(testTodoItem.getId()) &&
            detail.getUpdatedAt() != null
        ));
    }

    @Test
    void deleteTodoItem_ShouldDeleteFromBothStorages_WhenValidId() {
        // Given
        when(todoItemMapper.deleteById(1L)).thenReturn(1);
        doNothing().when(todoItemDetailRepository).deleteById(1L);

        // When
        todoItemHybridService.deleteTodoItem(1L);

        // Then
        verify(todoItemMapper).deleteById(1L);
        verify(todoItemDetailRepository).deleteById(1L);
    }

    @Test
    void searchTodoItemsByContent_ShouldReturnMatchingIds_WhenContentFound() {
        // Given
        List<TodoItemDetail> details = Arrays.asList(testDetail);
        when(todoItemDetailRepository.findByContentContaining("test")).thenReturn(details);

        // When
        List<Long> result = todoItemHybridService.searchTodoItemsByContent("test");

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(1L, result.get(0));
    }

    @Test
    void searchTodoItemsByContent_ShouldReturnEmptyList_WhenNoContentFound() {
        // Given
        when(todoItemDetailRepository.findByContentContaining("nonexistent")).thenReturn(Arrays.asList());

        // When
        List<Long> result = todoItemHybridService.searchTodoItemsByContent("nonexistent");

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void findTodoItemsByTags_ShouldReturnMatchingIds_WhenTagsFound() {
        // Given
        List<String> tags = Arrays.asList("test", "todo");
        List<TodoItemDetail> details = Arrays.asList(testDetail);
        when(todoItemDetailRepository.findByAnyTag(tags)).thenReturn(details);

        // When
        List<Long> result = todoItemHybridService.findTodoItemsByTags(tags);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(1L, result.get(0));
    }

    @Test
    void findTodoItemsByTags_ShouldReturnEmptyList_WhenNoTagsFound() {
        // Given
        List<String> tags = Arrays.asList("nonexistent");
        when(todoItemDetailRepository.findByAnyTag(tags)).thenReturn(Arrays.asList());

        // When
        List<Long> result = todoItemHybridService.findTodoItemsByTags(tags);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void findTodoItemsByCustomField_ShouldReturnMatchingIds_WhenFieldFound() {
        // Given
        List<TodoItemDetail> details = Arrays.asList(testDetail);
        when(todoItemDetailRepository.findByCustomField("priority", "high")).thenReturn(details);

        // When
        List<Long> result = todoItemHybridService.findTodoItemsByCustomField("priority", "high");

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(1L, result.get(0));
    }

    @Test
    void findTodoItemsByCustomField_ShouldReturnEmptyList_WhenFieldNotFound() {
        // Given
        when(todoItemDetailRepository.findByCustomField("nonexistent", "value")).thenReturn(Arrays.asList());

        // When
        List<Long> result = todoItemHybridService.findTodoItemsByCustomField("nonexistent", "value");

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void existsDetail_ShouldReturnTrue_WhenDetailExists() {
        // Given
        when(todoItemDetailRepository.existsById(1L)).thenReturn(true);

        // When
        boolean result = todoItemHybridService.existsDetail(1L);

        // Then
        assertTrue(result);
        verify(todoItemDetailRepository).existsById(1L);
    }

    @Test
    void existsDetail_ShouldReturnFalse_WhenDetailNotExists() {
        // Given
        when(todoItemDetailRepository.existsById(1L)).thenReturn(false);

        // When
        boolean result = todoItemHybridService.existsDetail(1L);

        // Then
        assertFalse(result);
        verify(todoItemDetailRepository).existsById(1L);
    }

    @Test
    void createTodoItem_ShouldHandleNullDetailProperties_WhenCreatingItem() {
        // Given
        TodoItemDetail detailWithNulls = new TodoItemDetail();
        detailWithNulls.setId(1L);
        when(todoItemMapper.insert(any(TodoItem.class))).thenReturn(1);
        when(todoItemDetailRepository.save(any(TodoItemDetail.class))).thenReturn(detailWithNulls);

        // When
        todoItemHybridService.createTodoItem(testTodoItem, detailWithNulls);

        // Then
        verify(todoItemDetailRepository).save(argThat(detail -> 
            detail.getId().equals(testTodoItem.getId()) &&
            detail.getVersion() == 1 &&
            detail.getCreatedAt() != null &&
            detail.getUpdatedAt() != null
        ));
    }

    @Test
    void updateCompleteTodoItem_ShouldHandleNullVersion_WhenUpdatingDetail() {
        // Given
        testDetail.setVersion(null);
        when(todoItemMapper.update(any(TodoItem.class))).thenReturn(1);
        when(todoItemDetailRepository.save(any(TodoItemDetail.class))).thenReturn(testDetail);

        // When
        todoItemHybridService.updateCompleteTodoItem(testTodoItem, testDetail);

        // Then
        verify(todoItemDetailRepository).save(argThat(detail -> 
            detail.getVersion() == 1
        ));
    }
}
