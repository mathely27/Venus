from pathlib import Path

from PySide6.QtCore import QProcess
from PySide6.QtWidgets import (
    QApplication, QHBoxLayout, QLineEdit, QPlainTextEdit, QPushButton,
    QVBoxLayout, QWidget,
)

app = QApplication([])
window = QWidget()
window.setWindowTitle("Venus")
window.resize(460, 320)

chat = QPlainTextEdit(readOnly=True)
prompt = QLineEdit(placeholderText="Ask Venus…")
send = QPushButton("➜", accessibleName="Send message")
row = QHBoxLayout()
row.addWidget(prompt)
row.addWidget(send)
layout = QVBoxLayout(window)
layout.addWidget(chat)
layout.addLayout(row)

agent = QProcess(window)
agent.setWorkingDirectory(str(Path(__file__).resolve().parent))


def submit():
    message = prompt.text().strip()
    if not message or agent.state() != QProcess.ProcessState.NotRunning:
        return
    chat.appendPlainText(f"You: {message}")
    prompt.clear()
    send.setEnabled(False)
    agent.start("java", ["-cp", ".:lib/*", "Venus", "--chat"])
    agent.write((message + "\n").encode("utf-8"))
    agent.closeWriteChannel()


def show_reply(exit_code, _status):
    output = bytes(agent.readAllStandardOutput()).decode("utf-8", errors="replace")
    error = bytes(agent.readAllStandardError()).decode("utf-8", errors="replace")
    reply = error.strip() if exit_code else output.strip()
    chat.appendPlainText(f"Venus: {reply or 'No reply received.'}")
    send.setEnabled(True)


def show_start_error(error):
    if error == QProcess.ProcessError.FailedToStart:
        chat.appendPlainText("Venus: Could not start Java. Check that java is on your PATH.")
        send.setEnabled(True)


agent.finished.connect(show_reply)
agent.errorOccurred.connect(show_start_error)
send.clicked.connect(submit)
prompt.returnPressed.connect(submit)
window.show()
app.exec()
