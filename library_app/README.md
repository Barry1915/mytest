# 图书管理系统

## 运行

```bash
cd /workspace/library_app
pip3 install --break-system-packages -r requirements.txt
python3 run.py
```

访问: http://localhost:5000

## 种子数据

```bash
python3 - <<'PY'
from app import create_app, db
from app.seed import seed_data
app = create_app()
with app.app_context():
    db.create_all()
    seed_data()
print('Seeded')
PY
```

