# AWS lab, with Moto first

## Local mock

Choose Compose `mock` or a Python 3.12 venv. In WSL, run in separate terminals from the repository root. The client uses hardwired loopback, fake credentials, short limits, disabled proxy and a unique disposable bucket.

```bash
python3 -m venv .venv
. .venv/bin/activate
python -m pip install -r infrastructure/aws/requirements.txt
moto_server -H 127.0.0.1 -p 5000
```

```bash
. .venv/bin/activate
python infrastructure/aws/mock_roundtrip.py
```

Mock tests exercise S3 API wiring and restore bytes. They provide no evidence about AWS IAM, actual interfaces, availability, or cost. [Moto server mode](https://docs.getmoto.org/en/latest/docs/server_mode.html) · [AWS endpoint overrides](https://docs.aws.amazon.com/cli/latest/userguide/cli-configure-endpoints.html)

## Offline plan preparation

Use OpenTofu 1.11.2 and AWS provider 6.28.0. Initialize with `tofu -chdir=infrastructure/aws init -backend=false`, then `tofu -chdir=infrastructure/aws validate`. Initialization retrieves providers. The default set of resources is empty. For reading a plan with credentials, use the separate live procedure below. [OpenTofu plan](https://opentofu.org/docs/cli/commands/plan/)

Run `tofu -chdir=infrastructure/aws test` on this supplied module. Its only included test file declares a mock AWS provider and runs plan assertions for the disabled defaults and private sandbox shape. [OpenTofu test](https://opentofu.org/docs/v1.11/cli/commands/test/)

## Live procedure for separately approved sandbox use

1. Confirm authorized account/region/principal, approved duration and cost range, named scope, local state path and cleanup responsibility. Use short-lived credentials for an isolated account or lab role. Check `aws sts get-caller-identity` before selecting a workspace. Keep credentials out of files and shell history.
2. Estimate VPC endpoints, ECR storage/scans, S3 requests/storage, logs, EC2/EBS and any EKS charges. The provided template creates no compute, load balancer, public subnets, Internet gateway or NAT service. Set a budget alert, then track actual charges and resource inventory. [AWS EKS pricing](https://aws.amazon.com/eks/pricing/) · [AWS Budgets](https://aws.amazon.com/aws-cost-management/aws-budgets/pricing/)
3. Use `tofu -chdir=infrastructure/aws workspace new tradinglab-sandbox` once. Create an ignored `sandbox.tfvars` with `enable_real_aws = true`, `approved_account_id`, `region` and an approved unique `sandbox_suffix`. Keep the state private.
4. Save `tofu -chdir=infrastructure/aws plan -var-file=sandbox.tfvars -out=tradinglab.tfplan` and review `tofu -chdir=infrastructure/aws show tradinglab.tfplan`. Verify all planned changes and IDs match authorization. Apply exactly the reviewed plan with `tofu -chdir=infrastructure/aws apply tradinglab.tfplan`. Any configuration change needs a fresh review. Confirm bucket access block, ECR immutability and the isolated security group after apply.
5. Before teardown, preserve only approved lab artifacts. If a bucket or repository contains test objects, list the specific resources and remove only authorized lab objects/images. Empty the bucket/repo explicitly when needed because the template refuses forced cleanup.
6. Review `tofu -chdir=infrastructure/aws plan -destroy -var-file=sandbox.tfvars -out=tradinglab-destroy.tfplan` with `tofu -chdir=infrastructure/aws show tradinglab-destroy.tfplan`. After authorized review, use `tofu -chdir=infrastructure/aws apply tradinglab-destroy.tfplan`. Inspect `tofu -chdir=infrastructure/aws state list`, confirm gone in the named account and region, and check delayed billing. Keep the transaction record privately.

## Compute design alternatives

For EC2, sketch one small instance in the private subnet plus a reviewed management path, a minimal workload role, restricted security group, encrypted root storage, resource tags and stop policy. The provided IAM example grants only read on the verified backup prefix, with EC2 trust. It needs an approved instance profile and explicit network endpoint/egress design before any workload can use it.

For EKS, sketch private cluster APIs, at least the required multi-AZ subnet layout, nodes or managed compute, workload identity, endpoints/DNS, image pull, registry permissions and quotas. Compare EKS control plane, worker and network costs with EC2 process ownership and update mechanics. These compute alternatives are design exercises; extend the template and review a separate plan if expressly authorized.
