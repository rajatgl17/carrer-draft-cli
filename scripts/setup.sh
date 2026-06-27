#!/bin/sh
set -e

## Setup pre-push (plus other hook files if any) git hook by copying scripts/hooks/* file to .git/hooks/*
HOOKS_DIR=".git/hooks"
if [ ! -d "$HOOKS_DIR" ]; then
  echo "❌ .git/hooks directory not found. Run this script from the project root."
  exit 1
fi
cp -f scripts/hooks/* "$HOOKS_DIR/"
chmod +x "$HOOKS_DIR"/*
echo "✅ Git hooks installed successfully from scripts/hooks/ → $HOOKS_DIR/"
