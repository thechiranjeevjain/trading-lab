mock_provider "aws" {}

run "disabled_by_default" {
  command = plan

  assert {
    condition     = !output.provisioning_enabled && length(aws_vpc.lab) == 0 && length(aws_ecr_repository.images) == 0 && length(aws_s3_bucket.backup) == 0 && length(aws_iam_role.reader) == 0
    error_message = "The unconfigured lab must plan zero AWS resources."
  }
}

run "named_mock_plan" {
  command = plan

  variables {
    enable_real_aws     = true
    approved_account_id = "111111111111"
    sandbox_suffix      = "mock-only"
  }

  assert {
    condition     = length(aws_vpc.lab) == 1 && !aws_subnet.private[0].map_public_ip_on_launch
    error_message = "The mock sandbox must plan exactly one VPC with private addressing."
  }

  assert {
    condition     = aws_s3_bucket_public_access_block.backup[0].block_public_policy && !aws_s3_bucket.backup[0].force_destroy
    error_message = "The mock backup bucket must block public policy and refuse forced deletion."
  }
}
