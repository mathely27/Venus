# 🪐 **Venus**

**Venus is a local AI assistant that runs on your Mac. It uses Ollama to answer questions, MySQL to save chat history, and a Python desktop interface for chatting.**

---

## ✨ **Features**

- **💬 Chat with a locally running AI model**
- **🗂️ Save and retrieve recent messages**
- **🖥️ Use Venus from the terminal or its desktop interface**
- **⚙️ Ask Venus to perform local tasks, such as opening apps or creating files**

---

## 📋 **Requirements**

- **macOS and Git**
- **Java JDK**
- **Ollama with the `qwen3:latest` model**
- **MySQL running locally with a database named `venus`**
- **Python 3 and PySide6 for the optional desktop interface**

---

## 🚀 **Installation & Usage**

### 1️⃣ **Clone the Repository**

```bash
git clone https://github.com/mathely27/Venus.git
cd Venus
```

---

### 2️⃣ **Open in Codex**

**Open the cloned `Venus` folder in Codex and paste this prompt:**

> **Help me run Venus on my Mac. Check Java, Ollama, and MySQL. Help me configure the local `venus` database, download `qwen3:latest`, and give me the commands to start Venus.**

---

### 3️⃣ **Set Up Ollama and MySQL**

- **Start Ollama and download the model:**

  ```bash
  ollama pull qwen3:latest
  ```

- **Start MySQL and create a database named `venus`.**
- **Check that the database settings in `Database.java` match your local setup. Keep your credentials private.**

---

### 4️⃣ **Build & Run Venus**

**From the repository folder, compile and start the Java app:**

```bash
javac -cp "lib/*" Venus.java Database.java Tools.java
java -cp ".:lib/*" Venus
```

**Type a message in the terminal and press Enter to start chatting.**

---

### 5️⃣ **Open the Desktop Interface (Optional)**

**After compiling the Java app, install PySide6 in a virtual environment and run `frontend.py`:**

```bash
python3 -m venv .venv
source .venv/bin/activate
python -m pip install PySide6
python frontend.py
```

---

## 🛠️ **Tech Stack**

- **Java**
- **Python and PySide6**
- **Ollama and Qwen3**
- **MySQL and JDBC**

---

## 🌟 **Support**

**If you find Venus useful, give the repository a ⭐ on GitHub!**
