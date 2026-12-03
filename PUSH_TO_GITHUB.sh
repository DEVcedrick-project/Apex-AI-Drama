#!/usr/bin/env bash
set -e
git init
git branch -M main
git add .
git commit -m "Initial Apex AI Drama Android + AdMob + Firebase + Supabase + Cloudflare setup"
git remote remove origin 2>/dev/null || true
git remote add origin https://github.com/DEVcedrick-project/Apex-AI-Drama.git
git push -u origin main
