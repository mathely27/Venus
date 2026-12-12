import re
from pathlib import Path
from PySide6.QtCore import QProcess
from PySide6.QtWidgets import QApplication, QHBoxLayout, QLineEdit, QPlainTextEdit, QPushButton, QVBoxLayout, QWidget

app = QApplication([])
win = QWidget()
win.setWindowTitle("Venus")
win.resize(460, 360)
chat = QPlainTextEdit(readOnly=True)
prompt = QLineEdit(placeholderText="Ask Venus...")
send_btn = QPushButton("Send")
row = QHBoxLayout()
row.addWidget(prompt)
row.addWidget(send_btn)
layout = QVBoxLayout(win)
layout.addWidget(chat)
layout.addLayout(row)

agent = QProcess(win)
agent.setWorkingDirectory(str(Path(__file__).parent))

def send():
    msg = prompt.text().strip()
    if not msg or agent.state() != QProcess.ProcessState.NotRunning: return
    chat.appendPlainText(f"You: {msg}")
    prompt.clear()
    send_btn.setEnabled(False)
    agent.start("java", ["-cp", ".:lib/*", "Venus"])
    agent.write(f"{msg}\nbye\n".encode())
    agent.closeWriteChannel()

def reply():
    out = re.sub(r"\x1b\[[0-9;]*m", "", bytes(agent.readAllStandardOutput()).decode(errors="replace"))
    err = bytes(agent.readAllStandardError()).decode(errors="replace").strip()
    text = out.split("Venus:", 1)[-1].rsplit("You:", 1)[0].strip() if "Venus:" in out else (err or "Bye!")
    chat.appendPlainText(f"Venus: {text}")
    send_btn.setEnabled(True)

agent.finished.connect(reply)
send_btn.clicked.connect(send)
prompt.returnPressed.connect(send)
win.show()
app.exec()
