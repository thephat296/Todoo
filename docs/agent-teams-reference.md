# Agent Teams — Master Reference Guide

> Source: https://code.claude.com/docs/en/agent-teams  
> Requires: Claude Code v2.1.32+, `CLAUDE_CODE_EXPERIMENTAL_AGENT_TEAMS=1`

---

## Table of Contents

1. [What Are Agent Teams?](#1-what-are-agent-teams)
2. [Enable Agent Teams](#2-enable-agent-teams)
3. [When to Use Agent Teams](#3-when-to-use-agent-teams)
4. [Agent Teams vs Subagents](#4-agent-teams-vs-subagents)
5. [Architecture](#5-architecture)
6. [Starting a Team](#6-starting-a-team)
7. [Display Modes](#7-display-modes)
8. [Controlling Your Team](#8-controlling-your-team)
9. [Task Management](#9-task-management)
10. [Permissions and Context](#10-permissions-and-context)
11. [Hooks for Quality Gates](#11-hooks-for-quality-gates)
12. [Token Costs](#12-token-costs)
13. [Best Practices](#13-best-practices)
14. [Use Case Examples](#14-use-case-examples)
15. [Troubleshooting](#15-troubleshooting)
16. [Known Limitations](#16-known-limitations)

---

## 1. What Are Agent Teams?

Agent teams coordinate **multiple Claude Code instances** working together on a task. One session acts as the **team lead** — it coordinates work, assigns tasks, and synthesizes results. **Teammates** work independently, each in its own context window, and can communicate directly with each other (not just through the lead).

Unlike subagents (which run within a single session and only report back to the main agent), teammates are **fully independent sessions** that can message each other directly.

---

## 2. Enable Agent Teams

Agent teams are **disabled by default**. Enable via `settings.local.json` or environment:

```json
{
  "env": {
    "CLAUDE_CODE_EXPERIMENTAL_AGENT_TEAMS": "1"
  }
}
```

Or via shell:
```bash
export CLAUDE_CODE_EXPERIMENTAL_AGENT_TEAMS=1
```

---

## 3. When to Use Agent Teams

### Strong Use Cases

| Use Case | Why Teams Help |
|---|---|
| **Research & review** | Multiple teammates investigate different aspects simultaneously, then share and challenge findings |
| **New modules/features** | Each teammate owns a separate piece without conflicts |
| **Debugging with competing hypotheses** | Teammates test different theories in parallel; converge faster |
| **Cross-layer coordination** | Frontend, backend, and tests each owned by a different teammate |

### When NOT to Use Agent Teams

- Sequential tasks (each step depends on the previous)
- Same-file edits (leads to overwrites)
- Work with many interdependencies
- Routine tasks (token cost not worth it)
- Simple tasks a single session handles fine

> **Rule of thumb**: Use agent teams when teammates can operate **independently**. Use a single session or subagents otherwise.

---

## 4. Agent Teams vs Subagents

| | Subagents | Agent Teams |
|---|---|---|
| **Context** | Own context window; results return to caller | Own context window; fully independent |
| **Communication** | Report results back to main agent only | Teammates message each other directly |
| **Coordination** | Main agent manages all work | Shared task list with self-coordination |
| **Best for** | Focused tasks where only the result matters | Complex work requiring discussion and collaboration |
| **Token cost** | Lower: results summarized back to main context | Higher: each teammate is a separate Claude instance |

**Decision rule**: Use subagents for quick, focused workers that report back. Use agent teams when teammates need to share findings, challenge each other, and coordinate on their own.

---

## 5. Architecture

### Components

| Component | Role |
|---|---|
| **Team lead** | The main Claude Code session; creates team, spawns teammates, coordinates work |
| **Teammates** | Separate Claude Code instances; each works on assigned tasks |
| **Task list** | Shared list of work items; teammates claim and complete tasks |
| **Mailbox** | Messaging system for agent-to-agent communication |

### Storage Locations

```
~/.claude/teams/{team-name}/config.json   # Team config (runtime state)
~/.claude/tasks/{team-name}/              # Task list
```

> **Warning**: Do NOT manually edit `config.json` — it is overwritten on every state update. To define reusable roles, use subagent definitions instead.

### How Teams Start

1. **You request a team** — explicitly ask Claude to create one
2. **Claude proposes a team** — Claude judges your task would benefit from parallel work and suggests it (you confirm before it proceeds)

Claude will never create a team without your approval.

---

## 6. Starting a Team

Tell Claude to create a team in natural language, describing the task and team structure:

```
I'm designing a CLI tool that helps developers track TODO comments across
their codebase. Create an agent team to explore this from different angles:
one teammate on UX, one on technical architecture, one playing devil's advocate.
```

Claude will:
1. Create a shared task list
2. Spawn teammates for each role
3. Have them explore the problem
4. Synthesize findings
5. Attempt team cleanup when finished

### Specifying Teammates and Models

```
Create a team with 4 teammates to refactor these modules in parallel.
Use Sonnet for each teammate.
```

### Using Subagent Definitions for Teammates

Reference a named [subagent](https://code.claude.com/docs/en/sub-agents) type when spawning:

```
Spawn a teammate using the security-reviewer agent type to audit the auth module.
```

Notes on subagent definitions as teammates:
- The definition's `tools` allowlist and `model` are honored
- The definition body is **appended** to the teammate's system prompt (not replaced)
- Team coordination tools (`SendMessage`, task tools) are always available even when `tools` restricts other tools
- `skills` and `mcpServers` frontmatter fields are **NOT** applied to teammates (those load from project/user settings instead)

---

## 7. Display Modes

### In-Process Mode (default fallback)

- All teammates run inside the main terminal
- `Shift+Down` — cycle through teammates
- Type to send a message to the focused teammate
- `Enter` — view teammate session; `Escape` — interrupt their current turn
- `Ctrl+T` — toggle the task list
- Works in any terminal, no extra setup required

### Split-Pane Mode

- Each teammate gets its own pane
- See all output simultaneously
- Click into a pane to interact directly
- Requires **tmux** or **iTerm2**

### Mode Configuration

Default is `"auto"` (split panes if already in tmux, otherwise in-process).

Set globally in `~/.claude.json`:
```json
{
  "teammateMode": "in-process"
}
```

Force for a single session:
```bash
claude --teammate-mode in-process
```

### Setting Up Split-Pane Mode

**tmux:**
```bash
# Install via package manager, e.g.:
brew install tmux       # macOS
apt install tmux        # Debian/Ubuntu

# Verify:
which tmux
```

**iTerm2:**
1. Install the [`it2` CLI](https://github.com/mkusaka/it2)
2. Enable Python API: **iTerm2 → Settings → General → Magic → Enable Python API**
3. Use `tmux -CC` in iTerm2 as the suggested entrypoint

> **Note**: Split panes are NOT supported in VS Code's integrated terminal, Windows Terminal, or Ghostty.

---

## 8. Controlling Your Team

All coordination is done via natural language to the lead.

### Talk to Teammates Directly

Every teammate is a full, independent Claude Code session. You can message any teammate directly:

- **In-process**: `Shift+Down` to cycle → type to message
- **Split-pane**: click into the pane

### Require Plan Approval Before Implementation

For complex or risky tasks:
```
Spawn an architect teammate to refactor the authentication module.
Require plan approval before they make any changes.
```

**Flow:**
1. Teammate works in read-only plan mode
2. Sends plan approval request to lead
3. Lead approves or rejects with feedback
4. If rejected → teammate stays in plan mode, revises, resubmits
5. Once approved → teammate exits plan mode and implements

You can influence the lead's approval criteria:
```
Only approve plans that include test coverage.
Reject plans that modify the database schema.
```

### Shut Down Teammates

Graceful shutdown:
```
Ask the researcher teammate to shut down
```

The teammate can approve (exits gracefully) or reject with an explanation.

### Clean Up the Team

```
Clean up the team
```

This removes all shared team resources. **Always clean up from the lead**, not from a teammate — teammates' team context may not resolve correctly.

> **Warning**: Cleanup fails if any teammates are still running. Shut them down first.

### Teammate Messaging Types

| Type | Behavior | When to Use |
|---|---|---|
| `message` | Send to one specific teammate | Targeted instructions or questions |
| `broadcast` | Send to all teammates simultaneously | Use sparingly — costs scale with team size |

The lead assigns each teammate a name at spawn time. Any teammate can message any other by name. To get predictable names, specify them in your spawn instruction.

---

## 9. Task Management

### Task States

- **Pending** — not yet started
- **In progress** — claimed by a teammate
- **Completed** — finished

### Task Dependencies

Tasks can depend on other tasks. A pending task with unresolved dependencies **cannot be claimed** until those dependencies complete. The system manages unblocking automatically.

### Assignment Modes

- **Lead assigns**: tell the lead which task to give which teammate
- **Self-claim**: after finishing a task, a teammate picks up the next unassigned, unblocked task on its own

Task claiming uses **file locking** to prevent race conditions when multiple teammates try to claim the same task simultaneously.

---

## 10. Permissions and Context

### Permissions

- Teammates **start with the lead's permission settings**
- If lead runs with `--dangerously-skip-permissions`, all teammates do too
- You can change individual teammate modes after spawning
- You **cannot** set per-teammate modes at spawn time

Pre-approve common operations before spawning teammates to reduce permission prompt interruptions.

### Context Each Teammate Receives

On spawn, a teammate loads:
- Same project context as a regular session (CLAUDE.md, MCP servers, skills)
- The spawn prompt from the lead

**Not inherited:**
- The lead's conversation history

### How Information Flows

| Mechanism | How It Works |
|---|---|
| **Automatic message delivery** | Messages between agents are delivered automatically; lead doesn't poll |
| **Idle notifications** | When a teammate finishes and stops, it automatically notifies the lead |
| **Shared task list** | All agents can see task status and claim available work |

---

## 11. Hooks for Quality Gates

Use hooks to enforce rules at key lifecycle points.

### Available Hooks

| Hook | Trigger | Use Case |
|---|---|---|
| `TeammateIdle` | Teammate is about to go idle | Exit code 2 to send feedback and keep the teammate working |
| `TaskCreated` | A task is being created | Exit code 2 to prevent creation and send feedback |
| `TaskCompleted` | A task is being marked complete | Exit code 2 to prevent completion and send feedback |

Configure in `.claude/settings.json` under the `hooks` key using the standard hook structure.

---

## 12. Token Costs

- Token usage **scales linearly** with team size — each teammate has its own context window
- Research, review, and new feature work: extra tokens are usually worthwhile
- Routine tasks: a single session is more cost-effective
- `broadcast` messages are especially expensive (scales with team size)

---

## 13. Best Practices

### Team Size

- **Start with 3–5 teammates** for most workflows
- Scale up only when work genuinely benefits from simultaneous teammates
- Three focused teammates often outperform five scattered ones
- Target ~**5–6 tasks per teammate** to keep everyone productive without excessive context switching

### Task Sizing

| Size | Problem | Symptom |
|---|---|---|
| Too small | Coordination overhead > benefit | More time coordinating than doing |
| Too large | Long stretches without check-ins | Risk of wasted effort if wrong direction |
| Just right | Self-contained, clear deliverable | A function, test file, or review section |

If the lead isn't creating enough tasks, ask it to split work into smaller pieces.

### Give Teammates Enough Context

Include task-specific details in the spawn prompt since teammates don't inherit lead conversation history:

```
Spawn a security reviewer teammate with the prompt:
"Review the authentication module at src/auth/ for security vulnerabilities.
Focus on token handling, session management, and input validation.
The app uses JWT tokens stored in httpOnly cookies.
Report any issues with severity ratings."
```

### Avoid File Conflicts

Two teammates editing the same file leads to overwrites. Design work so **each teammate owns a different set of files**.

### Wait for Teammates Before Proceeding

If the lead starts implementing instead of waiting:
```
Wait for your teammates to complete their tasks before proceeding
```

### Monitor and Steer

- Check in on teammates' progress regularly
- Redirect approaches that aren't working
- Synthesize findings as they come in
- Don't let teams run unattended for too long

### Start Simple

New to agent teams? Start with tasks that have clear boundaries and don't require writing code: reviewing a PR, researching a library, or investigating a bug.

### CLAUDE.md Works Normally

Teammates read CLAUDE.md from their working directory. Use it to provide project-specific guidance to all teammates automatically.

---

## 14. Use Case Examples

### Parallel Code Review

Split review criteria into independent domains so each gets thorough attention:

```
Create an agent team to review PR #142. Spawn three reviewers:
- One focused on security implications
- One checking performance impact
- One validating test coverage
Have them each review and report findings.
```

Each reviewer applies a different filter to the same PR. Lead synthesizes findings across all three.

### Debugging with Competing Hypotheses

When root cause is unclear, force adversarial investigation to avoid anchoring bias:

```
Users report the app exits after one message instead of staying connected.
Spawn 5 agent teammates to investigate different hypotheses.
Have them talk to each other to try to disprove each other's theories,
like a scientific debate. Update the findings doc with whatever consensus emerges.
```

**Why this works**: Sequential investigation anchors on the first plausible theory. Multiple independent investigators actively trying to disprove each other means the surviving theory is much more likely to be the actual root cause.

### Multi-Perspective Design Exploration

```
I'm designing a CLI tool that helps developers track TODO comments across
their codebase. Create an agent team to explore this from different angles:
one teammate on UX, one on technical architecture, one playing devil's advocate.
```

---

## 15. Troubleshooting

### Teammates Not Appearing

1. In in-process mode, press `Shift+Down` — teammates may be running but not visible
2. Check the task was complex enough to warrant a team (Claude decides)
3. For split panes, verify tmux is installed: `which tmux`
4. For iTerm2, verify `it2` CLI is installed and Python API is enabled

### Too Many Permission Prompts

Pre-approve common operations in permission settings **before** spawning teammates.

### Teammates Stopping on Errors

Check their output via `Shift+Down` (in-process) or clicking the pane (split mode), then:
- Give them additional instructions directly
- Spawn a replacement teammate to continue the work

### Lead Shuts Down Before Work Is Done

Tell it to keep going. You can also instruct it to wait for teammates before proceeding.

### Orphaned tmux Sessions

```bash
tmux ls
tmux kill-session -t <session-name>
```

### Task Status Lagging

If a task appears stuck but work is done, tell the lead to nudge the teammate or update the task status manually.

---

## 16. Known Limitations

| Limitation | Details |
|---|---|
| **No session resumption with in-process teammates** | `/resume` and `/rewind` don't restore in-process teammates. After resuming, lead may try to message non-existent teammates — spawn new ones |
| **Task status can lag** | Teammates sometimes fail to mark tasks complete, blocking dependents. Check and update manually if needed |
| **Slow shutdown** | Teammates finish their current request/tool call before shutting down |
| **One team per session** | Lead can only manage one team at a time. Clean up before starting a new one |
| **No nested teams** | Teammates cannot spawn their own teams or teammates. Only the lead can manage the team |
| **Lead is fixed** | The session that creates the team is the lead for its lifetime. Cannot promote a teammate or transfer leadership |
| **Permissions set at spawn** | All teammates start with the lead's permission mode. Can change individual modes post-spawn but not at spawn time |
| **Split panes require tmux or iTerm2** | Not supported in VS Code integrated terminal, Windows Terminal, or Ghostty |

---

## Quick Reference Card

```bash
# Enable agent teams
export CLAUDE_CODE_EXPERIMENTAL_AGENT_TEAMS=1

# Check Claude Code version (requires 2.1.32+)
claude --version

# Force in-process mode for one session
claude --teammate-mode in-process

# tmux navigation (split-pane mode)
Shift+Down       # cycle to next teammate
Ctrl+T           # toggle task list
Enter            # view teammate session
Escape           # interrupt current turn

# Cleanup orphaned tmux sessions
tmux ls
tmux kill-session -t <name>
```

**Key prompts:**
```
# Start a team
Create an agent team with [N] teammates to [task]. Each teammate should [role].

# Require plan approval
Spawn a teammate to [task]. Require plan approval before they make any changes.

# Prevent premature completion
Wait for your teammates to complete their tasks before proceeding.

# Graceful shutdown
Ask the [role] teammate to shut down.

# Cleanup
Clean up the team.
```
