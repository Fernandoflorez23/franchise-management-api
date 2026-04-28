output "postgres_container_name" {
  description = "Name of the PostgreSQL Docker container"
  value       = docker_container.postgres.name
}

output "postgres_connection_string" {
  description = "JDBC connection string for the database"
  value       = "jdbc:postgresql://localhost:${var.db_port}/${var.db_name}"
}

output "r2dbc_connection_string" {
  description = "R2DBC connection string for the database"
  value       = "r2dbc:postgresql://localhost:${var.db_port}/${var.db_name}"
}
