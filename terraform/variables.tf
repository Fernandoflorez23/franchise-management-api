variable "db_name" {
  description = "PostgreSQL database name"
  type        = string
  default     = "franchise_db"
}

variable "db_user" {
  description = "PostgreSQL username"
  type        = string
  default     = "franchise_user"
}

variable "db_password" {
  description = "PostgreSQL password"
  type        = string
  default     = "franchise_pass"
  sensitive   = true
}

variable "db_port" {
  description = "Host port mapped to PostgreSQL container"
  type        = number
  default     = 5432
}
