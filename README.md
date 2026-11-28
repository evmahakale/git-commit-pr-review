# Git PR Review Agent — Java 17 / Spring Boot / DeepSeek-Coder

A local-first POC: GitHub PR webhook -> GitHub App installation token -> changed Java diffs -> Ollama DeepSeek-Coder -> finding validation -> GitHub PR review comments.

**Safety policy:** publishes only GitHub `COMMENT` reviews. It never approves, requests changes, pushes code, executes PR code, or merges. Keep a human reviewer in the loop.

## Requirements
- Java 17+, Maven 3.9+
- Ollama installed and running
- GitHub App installed on a disposable test repository
- HTTPS tunnel for local webhook testing (ngrok or equivalent)

## 1. Ollama setup
```bash
ollama serve
ollama pull deepseek-coder:6.7b
ollama list
```
If that tag is unavailable for your Ollama library, use an available DeepSeek-Coder tag and set `OLLAMA_MODEL` to the exact tag. Model size determines RAM/VRAM requirements.

Test:
```bash
curl http://localhost:11434/api/chat -H 'Content-Type: application/json' -d '{"model":"deepseek-coder:6.7b","messages":[{"role":"user","content":"Reply with JSON only: {\"ok\":true}"}],"stream":false}'
```

## 2. Create GitHub App
GitHub -> Settings -> Developer settings -> GitHub Apps -> New GitHub App.
- Name: Local AI PR Reviewer
- Webhook enabled; URL: `https://YOUR-TUNNEL/webhooks/github`
- Set a long random webhook secret; keep it for `GITHUB_WEBHOOK_SECRET`.
- Subscribe to **Pull request** events.
- Repository permissions: **Pull requests: Read & write**, **Metadata: Read-only**.
- Do not grant Contents write, Administration, Checks write, Actions write, or merge permissions.
- Create app, note App ID, generate/download private key PEM, install app on a test repository.

The app uses its RSA private key to sign a short-lived JWT, exchanges it for an installation access token, and uses that token to read changed files and publish review comments.

## 3. Local webhook
Run `ngrok http 8080` (or an equivalent HTTPS tunnel), then set the GitHub App webhook URL to the HTTPS forwarding address plus `/webhooks/github`. Never expose this endpoint without signature validation; the app checks `X-Hub-Signature-256`.

## 4. Configure and start
```bash
export GITHUB_APP_ID='YOUR_APP_ID'
export GITHUB_PRIVATE_KEY_PATH='/absolute/path/app.private-key.pem'
export GITHUB_WEBHOOK_SECRET='your-webhook-secret'
export OLLAMA_BASE_URL='http://localhost:11434'
export OLLAMA_MODEL='deepseek-coder:6.7b'
export CONFIDENCE_THRESHOLD='0.70'
mvn clean test
mvn spring-boot:run
```
Health check: `curl http://localhost:8080/webhooks/health`

For a local smoke test only, `GITHUB_TOKEN` can supply a fine-grained PAT with access only to the test repo and Pull requests read/write. GitHub App auth is preferred. Never use a broad PAT in production.

## 5. End-to-end test
1. Start Ollama; verify `ollama list` shows the selected model.
2. Start Spring Boot; start HTTPS tunnel.
3. Update GitHub App webhook URL and ensure app is installed on test repo.
4. Open a PR changing a `.java` file.
5. Inspect application logs and PR Conversation / Files changed tabs.
6. Test a clean PR too; zero findings is a valid result.

Processes `opened`, `reopened`, `synchronize`; ignores other PR actions and non-PR events.

## 6. How findings are anchored
The agent parses unified diff hunk headers and accepts only findings whose path is a changed `.java` file and whose line is an added line. Findings below the configured confidence threshold or with invalid severity are discarded. Accepted findings are posted as inline comments with `side=RIGHT`.

## 7. Configuration
| Variable | Default | Meaning |
|---|---|---|
| `GITHUB_APP_ID` | empty | GitHub App ID |
| `GITHUB_PRIVATE_KEY_PATH` | empty | RSA PKCS#8 PEM file |
| `GITHUB_WEBHOOK_SECRET` | empty | HMAC secret |
| `GITHUB_TOKEN` | empty | Optional PAT fallback for local tests |
| `OLLAMA_BASE_URL` | localhost:11434 | Ollama endpoint |
| `OLLAMA_MODEL` | deepseek-coder:6.7b | Exact Ollama model tag |
| `MAX_FILES` | 30 | Max changed files considered |
| `MAX_PATCH_CHARS` | 60000 | Max diff chars sent to model |
| `CONFIDENCE_THRESHOLD` | 0.70 | Model self-reported threshold |
| `REVIEW_ENABLED` | true | Master switch |

## 8. Known POC limitations and production hardening
- Synchronous webhook processing can exceed GitHub's webhook response window for large PRs. Production: acknowledge quickly, enqueue a durable job (Kafka/SQS/DB outbox), add idempotency by repo + PR + head SHA, retries, rate-limit handling and dead-letter queue.
- The current code uses the first 100 changed files, limits analysis to configured file count, and skips files without text patches. Add pagination for large PRs.
- Diff-only analysis can miss surrounding code and tests. Next iteration: fetch bounded context from the PR head SHA and redact secrets before model submission.
- The model's confidence is self-reported, not calibrated. Build a labelled evaluation corpus and measure precision/false-positive rate before tuning thresholds.
- Add request body limits, deduplication, audit storage, metrics, structured logging, secret scanning, dependency scanning and operational alerts.
- Never execute untrusted PR code. Treat repository text as untrusted prompt input. Do not provide model tools that can merge, push, or alter repository settings.

## Endpoints
- `GET /webhooks/health`
- `POST /webhooks/github`

## Troubleshooting
- **401 webhook:** secret mismatch; verify exact secret and do not reserialize body before HMAC verification.
- **GitHub 401/403:** check App ID, PEM, installation on repo, and Pull requests read/write permission.
- **Ollama refused:** start `ollama serve`; ensure URL is reachable from app/container.
- **No comments:** check model response, exact file path, added line number, severity, and confidence threshold.
- **Docker cannot reach Ollama:** `localhost` inside container is the container itself; use a host-reachable address.

