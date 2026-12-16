# Local platform labs

Practise one profile at a time, on a trusted workstation and named local context. Use Docker Engine or Docker Desktop in personal mode. The examples use Compose 5.3.1, kind 0.32.0, kubectl 1.36.1, Helm 4.2.3 and the pinned images in the Compose file and Dockerfiles. The baseline Java process has a small JVM heap fraction and performs only synthetic health, metrics and boot-state I/O. [Compose profiles](https://docs.docker.com/compose/how-tos/profiles/)

## Docker and Compose

The optional GitHub image job packages the JAR with the Maven Wrapper on the runner, then supplies `target/` as the `app-artifact` build context for the `prebuilt` stage. Both image paths share the same runtime base. The local commands below exercise the default source build. [Docker build contexts](https://docs.docker.com/build/concepts/context/)

Run from the repository root.

```bash
docker build -f infrastructure/docker/Dockerfile -t tradinglab:local .
docker run --rm --network none tradinglab:local smoke
docker image inspect tradinglab:local --format '{{.Config.User}}'
docker compose -f infrastructure/docker/compose.yaml --profile app config --quiet
docker compose -f infrastructure/docker/compose.yaml --profile app up -d --build
curl -fsS http://127.0.0.1:8080/live
curl -fsS http://127.0.0.1:8080/metrics
docker compose -f infrastructure/docker/compose.yaml --profile app restart lab
curl -fsS http://127.0.0.1:8080/metrics
docker compose -f infrastructure/docker/compose.yaml --profile app logs --tail=30 lab
docker compose -f infrastructure/docker/compose.yaml --profile app down
```

Check startup after each restart before recording the metric. The counter belongs to the named development volume. Inspect resource caps and SIGTERM with `docker inspect` and `docker stats --no-stream`. See [storage](STORAGE.md) for actual trade and recovery demo. Start optional `kafka`, `db`, `mock` or `metrics` with the same profile syntax. The `metrics` profile also starts the app. Use `docker compose -f infrastructure/docker/compose.yaml --profile metrics stop lab` to simulate a scrape target loss, and `start lab` to recover. Limit destructive cleanup to approved lab volumes. A normal `down` keeps data. Run `docker volume ls --filter label=com.docker.compose.project=tradinglab` to identify the exact lab volumes first.

After an independent capstone attempt, run `docker compose -f infrastructure/docker/compose.yaml --profile capstone run --build --rm capstone`. This opt-in reference container uses no runtime network. Each run writes a unique directory to the separate capstone volume and prints the recovered inventory report.

Prometheus targets at `http://127.0.0.1:9090/targets` and Grafana at `http://127.0.0.1:3000` show health, scrape availability and the restart counter. Add histogram buckets, rejection and queue gauges once actual commands are wired. SLO example for discussion: 99% of accepted synthetic orders acknowledge within a chosen local deadline under stated load. Set it after measuring. [Prometheus metric types](https://prometheus.io/docs/concepts/metric_types/)

## kind and one writer

```bash
kind create cluster --name tradinglab --config infrastructure/kubernetes/kind/cluster.yaml --image kindest/node:v1.36.1@sha256:3489c7674813ba5d8b1a9977baea8a6e553784dab7b84759d1014dbd78f7ebd5
kind load docker-image tradinglab:local --name tradinglab
kubectl --context kind-tradinglab apply -f infrastructure/kubernetes/stateful-lab.yaml
kubectl --context kind-tradinglab -n tradinglab rollout status deploy/tradinglab --timeout=120s
kubectl --context kind-tradinglab -n tradinglab get pods,pvc
kubectl --context kind-tradinglab -n tradinglab port-forward service/tradinglab 8080:8080 --address 127.0.0.1
```

Stop the port forward before deleting the Pod. Delete only the Pod of the lab deployment, then wait for rollout and start the port forward again. Compare `/metrics` to observe persistence. The provided PVC survives a Pod restart on the named local cluster. A single-node cluster and PVC are insufficient for independent backup. [kind quickstart](https://kind.sigs.k8s.io/docs/user/quick-start/) · [Kubernetes Pod lifecycle](https://kubernetes.io/docs/concepts/workloads/pods/pod-lifecycle/)

```bash
kubectl --context kind-tradinglab -n tradinglab delete pod -l app=tradinglab
kubectl --context kind-tradinglab -n tradinglab rollout status deploy/tradinglab --timeout=120s
```

## Stateless rollout and rollback

Render first, then use the same disposable kind namespace. Use CI with read-only source permissions and no registry publishing. Kubernetes stores desired revisions. Use `kubectl describe` and events to understand readiness before rolling back. If a config change follows a deployment rollback, reconcile it in Helm as well.

```bash
helm lint infrastructure/kubernetes/rollout
helm template tradinglab-roll infrastructure/kubernetes/rollout --namespace tradinglab
helm upgrade --install tradinglab-roll infrastructure/kubernetes/rollout --kube-context kind-tradinglab -n tradinglab
kubectl --context kind-tradinglab -n tradinglab rollout status deploy/tradinglab-roll --timeout=60s
helm upgrade tradinglab-roll infrastructure/kubernetes/rollout --kube-context kind-tradinglab -n tradinglab --set readinessPath=/invalid
kubectl --context kind-tradinglab -n tradinglab rollout status deploy/tradinglab-roll --timeout=60s
kubectl --context kind-tradinglab -n tradinglab describe deploy/tradinglab-roll
helm rollback tradinglab-roll 1 --kube-context kind-tradinglab -n tradinglab --wait --timeout 90s
```

Compare ConfigMaps, Secrets, and encrypted application secrets management. Use a synthetic dummy value for demonstrations and avoid literal tokens in command history, Git or manifests. Render output is syntax/layout evidence. Runtime validation needs the local cluster. [Helm template](https://helm.sh/docs/helm/helm_template/)

## Cleanup

Stop active port forwards. Delete only the intended disposable local cluster with `kind delete cluster --name tradinglab` if its PVC data is no longer needed. This removes that cluster and its local data. Normal Compose cleanup uses its named project and `down` without volume removal. Keep benchmark logs, commands and failure evidence outside the runtime directories if you plan to delete them.
