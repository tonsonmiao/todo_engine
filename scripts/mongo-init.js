// MongoDB initialization script for TODO Engine
// This script creates the necessary databases and collections

// Switch to the todo_engine database
db = db.getSiblingDB('todo_engine');

// Create collections with validation rules
db.createCollection('todo_item_details', {
  validator: {
    $jsonSchema: {
      bsonType: 'object',
      required: ['_id', 'title', 'created_at', 'updated_at', 'version'],
      properties: {
        _id: {
          bsonType: 'long',
          description: 'TODO item ID (Snowflake ID) must be a long integer'
        },
        title: {
          bsonType: 'string',
          minLength: 1,
          maxLength: 200,
          description: 'Title must be a string between 1 and 200 characters'
        },
        description: {
          bsonType: 'string',
          description: 'Description must be a string'
        },
        content: {
          bsonType: 'string',
          description: 'Content must be a string'
        },
        tags: {
          bsonType: 'array',
          items: {
            bsonType: 'string'
          },
          description: 'Tags must be an array of strings'
        },
        custom_fields: {
          bsonType: 'object',
          description: 'Custom fields must be an object'
        },
        attachments: {
          bsonType: 'array',
          items: {
            bsonType: 'object',
            required: ['file_id', 'file_name', 'file_type', 'file_size', 'file_url', 'uploaded_at', 'uploaded_by'],
            properties: {
              file_id: { bsonType: 'string' },
              file_name: { bsonType: 'string' },
              file_type: { bsonType: 'string' },
              file_size: { bsonType: 'long' },
              file_url: { bsonType: 'string' },
              uploaded_at: { bsonType: 'date' },
              uploaded_by: { bsonType: 'long' }
            }
          }
        },
        checklist: {
          bsonType: 'array',
          items: {
            bsonType: 'object',
            required: ['id', 'text', 'completed', 'created_at'],
            properties: {
              id: { bsonType: 'string' },
              text: { bsonType: 'string' },
              completed: { bsonType: 'bool' },
              created_at: { bsonType: 'date' },
              completed_at: { bsonType: 'date' }
            }
          }
        },
        notes: {
          bsonType: 'array',
          items: {
            bsonType: 'object',
            required: ['id', 'content', 'author_id', 'created_at'],
            properties: {
              id: { bsonType: 'string' },
              content: { bsonType: 'string' },
              author_id: { bsonType: 'long' },
              created_at: { bsonType: 'date' },
              updated_at: { bsonType: 'date' }
            }
          }
        },
        metadata: {
          bsonType: 'object',
          description: 'Metadata must be an object'
        },
        created_at: {
          bsonType: 'date',
          description: 'Created at must be a date'
        },
        updated_at: {
          bsonType: 'date',
          description: 'Updated at must be a date'
        },
        version: {
          bsonType: 'int',
          minimum: 1,
          description: 'Version must be an integer >= 1'
        }
      }
    }
  }
});

// Create indexes for better performance
db.todo_item_details.createIndex({ "_id": 1 }, { unique: true });
db.todo_item_details.createIndex({ "tags": 1 });
db.todo_item_details.createIndex({ "created_at": 1 });
db.todo_item_details.createIndex({ "updated_at": 1 });
db.todo_item_details.createIndex({ "title": "text", "description": "text", "content": "text" });

// Create a compound index for custom fields
db.todo_item_details.createIndex({ "custom_fields": 1 });

// Create user for application access
db.createUser({
  user: 'todo_app',
  pwd: 'todo_app_password',
  roles: [
    {
      role: 'readWrite',
      db: 'todo_engine'
    }
  ]
});

print('MongoDB initialization completed successfully!');
print('Database: todo_engine');
print('Collection: todo_item_details');
print('User: todo_app');
print('Indexes created for performance optimization');
