terraform {
  required_version = "= 1.11.2"
  required_providers {
    aws = {
      source  = "hashicorp/aws"
      version = "= 6.28.0"
    }
  }
}

variable "enable_real_aws" {
  type    = bool
  default = false
}

variable "approved_account_id" {
  type    = string
  default = "000000000000"
  validation {
    condition     = can(regex("^[0-9]{12}$", var.approved_account_id))
    error_message = "Supply a twelve-digit sandbox account ID."
  }
}

variable "region" {
  type    = string
  default = "ap-south-1"
}

variable "sandbox_suffix" {
  type    = string
  default = "local-off"
  validation {
    condition     = can(regex("^[a-z0-9][a-z0-9-]{2,22}[a-z0-9]$", var.sandbox_suffix))
    error_message = "Use a lowercase dedicated sandbox suffix of 4 through 24 characters."
  }
}

provider "aws" {
  region              = var.region
  allowed_account_ids = [var.approved_account_id]
  default_tags {
    tags = {
      Project = "TradingLab"
      Scope   = var.sandbox_suffix
    }
  }
}

locals {
  count_if_enabled = var.enable_real_aws ? 1 : 0
  name             = "tradinglab-${var.sandbox_suffix}"
}

resource "aws_vpc" "lab" {
  count                = local.count_if_enabled
  cidr_block           = "10.66.0.0/24"
  enable_dns_support   = true
  enable_dns_hostnames = true
  tags                 = { Name = local.name }

  lifecycle {
    precondition {
      condition     = var.approved_account_id != "000000000000" && var.sandbox_suffix != "local-off"
      error_message = "An isolated approved AWS account and unique sandbox suffix are required."
    }
  }
}

resource "aws_subnet" "private" {
  count                   = local.count_if_enabled
  vpc_id                  = aws_vpc.lab[0].id
  cidr_block              = "10.66.0.0/26"
  map_public_ip_on_launch = false
  tags                    = { Name = local.name }
}

resource "aws_security_group" "isolated" {
  count       = local.count_if_enabled
  name        = local.name
  description = "TradingLab dedicated isolated network"
  vpc_id      = aws_vpc.lab[0].id
  ingress     = []
  egress      = []
}

resource "aws_ecr_repository" "images" {
  count                = local.count_if_enabled
  name                 = local.name
  image_tag_mutability = "IMMUTABLE"
  force_delete         = false

  image_scanning_configuration {
    scan_on_push = true
  }
}

resource "aws_s3_bucket" "backup" {
  count         = local.count_if_enabled
  bucket        = "${local.name}-${var.approved_account_id}"
  force_destroy = false
}

resource "aws_s3_bucket_public_access_block" "backup" {
  count                   = local.count_if_enabled
  bucket                  = aws_s3_bucket.backup[0].id
  block_public_acls       = true
  block_public_policy     = true
  ignore_public_acls      = true
  restrict_public_buckets = true
}

resource "aws_s3_bucket_server_side_encryption_configuration" "backup" {
  count  = local.count_if_enabled
  bucket = aws_s3_bucket.backup[0].id
  rule {
    apply_server_side_encryption_by_default {
      sse_algorithm = "AES256"
    }
  }
}

resource "aws_iam_role" "reader" {
  count = local.count_if_enabled
  name  = local.name
  assume_role_policy = jsonencode({
    Version = "2012-10-17"
    Statement = [{
      Effect    = "Allow"
      Principal = { Service = "ec2.amazonaws.com" }
      Action    = "sts:AssumeRole"
    }]
  })
}

resource "aws_iam_role_policy" "read_backups" {
  count = local.count_if_enabled
  name  = "read-verified-fixtures"
  role  = aws_iam_role.reader[0].name
  policy = jsonencode({
    Version = "2012-10-17"
    Statement = [{
      Effect   = "Allow"
      Action   = ["s3:GetObject"]
      Resource = ["${aws_s3_bucket.backup[0].arn}/verified/*"]
    }]
  })
}

output "provisioning_enabled" {
  value = var.enable_real_aws
}
