from pathlib import Path
import subprocess
import threading
import tkinter as tk
window = tk.Tk()
window.title("VENUS")
window.geometry("500x700")
window.configure(bg="black")
proc = subprocess.Popen(
    ["java", "-cp", ".:lib/mysql-connector-j-26.10.0.jar", "Venus"],
    cwd=Path(__file__).resolve().parent,
    stdin=subprocess.PIPE, stdout=subprocess.PIPE, stderr=subprocess.STDOUT,
    text=True, bufsize=1,
)
chat = tk.Text(window, bg="black", fg="white", font=("Arial", 14), height=15, wrap="word")
chat.pack(padx=20, pady=(20, 5), fill="both", expand=True)
input_box = tk.Entry(window, bg="black", fg="white", insertbackground="white", font=("Arial", 14))
input_box.pack(padx=20, pady=10, fill="x")
def show_message(text):
    chat.insert(tk.END, text + "\n")
    chat.see(tk.END)
def send_message(event=None):
    user = input_box.get().strip()
    if not user:
        return
    show_message("YOU -> " + user)
    input_box.delete(0, tk.END)
    try:
        proc.stdin.write(user + "\n")
        proc.stdin.flush()
    except BrokenPipeError:
        show_message("Venus has stopped. Reopen the window to start it again.")
def read_output():
    for line in proc.stdout:
        clean = line.removeprefix("You: ").rstrip("\n")
        if clean:
            text = "VENUS -> " + clean[7:] if clean.startswith("Venus: ") else clean
            window.after(0, show_message, text)
def close_window():
    if proc.poll() is None:
        proc.terminate()
        proc.wait()
    window.destroy()
send_button = tk.Button(window, text="SEND", command=send_message)
send_button.pack(pady=(0, 15))
input_box.bind("<Return>", send_message)
threading.Thread(target=read_output, daemon=True).start()
window.protocol("WM_DELETE_WINDOW", close_window)
input_box.focus()
window.mainloop()
