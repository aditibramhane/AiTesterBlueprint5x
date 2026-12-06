# VWO Playwright Python Automation

Production-oriented Playwright and pytest POM framework for the live VWO login page.

## Install

```powershell
cd VWO-Playwright-Automation
python -m venv .venv
.\.venv\Scripts\Activate.ps1
python -m pip install -r requirements.txt
python -m playwright install chromium
```

Copy `.env.example` to `.env`. Add real valid test credentials only through environment variables.

## Run

```powershell
python -m pytest tests/login-valid.py
python -m pytest tests/login-invalid.py
python -m pytest
python -m pytest tests/login-valid.py --headed
python -m pytest tests/login-invalid.py --headed
python -m pytest --tracing retain-on-failure
python -m pytest tests/login-valid.py --pdb
```

Allure:

```powershell
python -m pytest
allure generate allure-results --clean -o allure-report
allure open allure-report
```

Valid-login coverage is skipped unless `VWO_VALID_EMAIL` and `VWO_VALID_PASSWORD` are set.
