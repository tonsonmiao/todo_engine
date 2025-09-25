package com.sleekflow.todoengine.database.repository;

import com.sleekflow.todoengine.database.document.TodoItemDetail;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * MongoDB repository for TODOs item details
 */
@Repository
public interface TodoItemDetailRepository extends MongoRepository<TodoItemDetail, Long> {
    
    /**
     * Find by TODOs item ID
     * @param id TODOs item ID
     * @return Optional TodoItemDetail
     */
    @NonNull
    Optional<TodoItemDetail> findById(@NonNull Long id);
    
    /**
     * Find by tags containing specific tag
     * @param tag Tag to search for
     * @return List of TodoItemDetail
     */
    @Query("{ 'tags': { $in: [?0] } }")
    List<TodoItemDetail> findByTagsContaining(String tag);
    
    /**
     * Find by custom field
     * @param fieldName Custom field name
     * @param fieldValue Custom field value
     * @return List of TodoItemDetail
     */
    @Query("{ 'custom_fields.?0': ?1 }")
    List<TodoItemDetail> findByCustomField(String fieldName, Object fieldValue);
    
    /**
     * Find by multiple tags
     * @param tags List of tags
     * @return List of TodoItemDetail
     */
    @Query("{ 'tags': { $all: ?0 } }")
    List<TodoItemDetail> findByAllTags(List<String> tags);
    
    /**
     * Find by any of the tags
     * @param tags List of tags
     * @return List of TodoItemDetail
     */
    @Query("{ 'tags': { $in: ?0 } }")
    List<TodoItemDetail> findByAnyTag(List<String> tags);
    
    /**
     * Find by content containing text
     * @param text Text to search for
     * @return List of TodoItemDetail
     */
    @Query("{ $or: [ { 'title': { $regex: ?0, $options: 'i' } }, { 'description': { $regex: ?0, $options: 'i' } }, { 'content': { $regex: ?0, $options: 'i' } } ] }")
    List<TodoItemDetail> findByContentContaining(String text);
    
    /**
     * Find by attachment file type
     * @param fileType File type to search for
     * @return List of TodoItemDetail
     */
    @Query("{ 'attachments.file_type': ?0 }")
    List<TodoItemDetail> findByAttachmentFileType(String fileType);
    
    /**
     * Find by checklist completion status
     * @param completed Completion status
     * @return List of TodoItemDetail
     */
    @Query("{ 'checklist.completed': ?0 }")
    List<TodoItemDetail> findByChecklistCompletion(Boolean completed);
    
    /**
     * Delete by TODOs item ID
     * @param id TODOs item ID
     */
    void deleteById(@NonNull Long id);
    
    /**
     * Check if exists by ID
     * @param id TODOs item ID
     * @return true if exists, false otherwise
     */
    boolean existsById(@NonNull Long id);
}
