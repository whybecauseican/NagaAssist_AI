# 🚀 Guide: Push NagaAssist to GitHub

## Repository URL
```
git@github.com:whybecauseican/NagaAssist_AI.git
```

## Steps to Push

### Option 1: Using Git Bash (Recommended)
Open **Git Bash** in the `NagaAssist` folder and run these commands:

```bash
# Navigate to project folder
cd NagaAssist

# Initialize git (if not already initialized)
git init

# Add remote repository
git remote add origin git@github.com:whybecauseican/NagaAssist_AI.git

# Set branch to main
git branch -M main

# Add all files
git add .

# Commit changes
git commit -m "Initial commit: NagaAssist - AI-powered health services navigation app"

# Push to GitHub
git push -u origin main
```

### Option 2: Using HTTPS (if SSH doesn't work)
If you get SSH errors, use HTTPS instead:

```bash
# Remove SSH remote (if added)
git remote remove origin

# Add HTTPS remote
git remote add origin https://github.com/whybecauseican/NagaAssist_AI.git

# Push to GitHub
git push -u origin main
```

## Important Notes

1. **First time?** You'll be asked to authenticate with GitHub
2. **SSH Key?** If using SSH, make sure your SSH key is set up in GitHub
3. **HTTPS?** You'll need to use a Personal Access Token instead of password

## Troubleshooting

### If git is not recognized:
- Install Git from: https://git-scm.com/download/win
- Or use GitHub Desktop: https://desktop.github.com/

### If you get "remote origin already exists":
```bash
git remote remove origin
git remote add origin git@github.com:whybecauseican/NagaAssist_AI.git
```

### If you need to force push (be careful!):
```bash
git push -u origin main --force
```


