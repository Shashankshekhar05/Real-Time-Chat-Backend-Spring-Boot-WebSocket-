# GitHub Repository Setup Guide

## Quick Start

Follow these steps to create and push your project to GitHub:

### 1. Initialize Git Repository

```bash
cd "c:\Users\shashank shekhar\Downloads\Real-Time Socket-Based Assignment"
git init
git add .
git commit -m "Initial commit: Real-time chat backend with WebSocket and JWT"
```

### 2. Create GitHub Repository

1. Go to https://github.com/new
2. Repository name: `real-time-chat-backend`
3. Description: `Real-time one-to-one chat backend with Java Spring Boot, WebSocket, and JWT authentication`
4. Set to **Public**
5. **Do NOT** initialize with README (we already have one)
6. Click "Create repository"

### 3. Push to GitHub

```bash
git remote add origin https://github.com/YOUR_USERNAME/real-time-chat-backend.git
git branch -M main
git push -u origin main
```

Replace `YOUR_USERNAME` with your GitHub username.

### 4. Verify Upload

Visit your repository URL and verify all files are present:
- Source code in `src/main/java/`
- Tests in `src/test/java/`
- `README.md`
- `pom.xml`
- `database-setup.sql`
- `websocket-test-client.html`

## Alternative: GitHub Desktop

If you prefer a GUI:

1. Download and install [GitHub Desktop](https://desktop.github.com/)
2. Open GitHub Desktop
3. File → Add Local Repository
4. Select folder: `c:\Users\shashank shekhar\Downloads\Real-Time Socket-Based Assignment`
5. Click "Publish repository"
6. Set name, description, and public visibility
7. Click "Publish Repository"

## What's Included in the Repository

✅ Complete Spring Boot backend source code  
✅ Database schema and setup scripts  
✅ Comprehensive README with setup instructions  
✅ Unit and integration tests  
✅ WebSocket test client (HTML)  
✅ Maven configuration (pom.xml)  
✅ .gitignore for Java/Maven projects  

## Repository README Highlights

Your `README.md` includes:
- Features overview
- Technology stack
- Prerequisites and setup instructions
- API endpoint documentation
- WebSocket event documentation
- Database schema
- Testing instructions
- Troubleshooting guide

This makes your repository ready for immediate use by others!
