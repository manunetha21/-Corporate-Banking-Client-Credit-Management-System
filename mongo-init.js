// MongoDB initialization script
// This runs when the MongoDB container first starts
// Note: 'db' is a global variable provided by MongoDB shell

// Switch to the corporate_banking database
const database = db.getSiblingDB("corporate_banking")

// Create collections
database.createCollection("users")
database.createCollection("clients")
database.createCollection("creditRequests")

// Create indexes for better performance
database.users.createIndex({ username: 1 }, { unique: true })
database.users.createIndex({ email: 1 }, { unique: true })
database.clients.createIndex({ rmId: 1 })
database.clients.createIndex({ companyName: 1 })
database.creditRequests.createIndex({ submittedBy: 1 })
database.creditRequests.createIndex({ clientId: 1 })

print("Database and collections created successfully")
print("Indexes created for optimized queries")
