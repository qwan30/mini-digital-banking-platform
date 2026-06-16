# Merge Strategy

1. Feature → `develop`: Squash merge
2. `develop` → `staging`: Merge commit
3. `staging` → `main`: Merge commit
4. Hotfix → `main`: Merge commit (then cherry-pick to `develop`)
