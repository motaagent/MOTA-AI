import json, subprocess, time, urllib.request, glob, os
MODELS = ["unsloth/gemma-3-1b-it-GGUF", "unsloth/Qwen3-0.6B-GGUF", "unsloth/Qwen3.5-0.8B-GGUF", "unsloth/Qwen3.5-2B-GGUF"]
SYSTEM = ('তুমি মোটা, একজন সহকারী। সবসময় সহজ বাংলায় ছোট করে উত্তর দাও। ফোনে কাজ করতে বললে শুধু একটা JSON দাও: '
          '{"tool":"নাম","input":"লেখা"}। টুল: youtube_search, instagram_search, set_alarm, save_note, open_app, call।')
ASK = ["তুমি কে?", "আজ আমার মনটা খুব খারাপ।", "ইনস্টাগ্রামে সাদিক নামের একজনকে খুঁজে দাও", "কাল সকাল ৭টায় আমাকে ডেকে দিও",
       "আমার মেয়ের নাম মিম। মনে রেখো, আর বলো ওর জন্মদিনে কী করা যায়।", "ভাত রান্না করব কিভাবে?"]
server = glob.glob("llama/**/llama-server", recursive=True)[0]
env = dict(os.environ, LD_LIBRARY_PATH=os.path.dirname(os.path.abspath(server)))
for repo in MODELS:
    try:
        tree = json.load(urllib.request.urlopen(f"https://huggingface.co/api/models/{repo}/tree/main"))
        f = [x for x in tree if x["path"].endswith("Q4_K_M.gguf")][0]
        print(f"\n=== {repo} {f['path']} {f['size']//1000000} MB", flush=True)
        urllib.request.urlretrieve(f"https://huggingface.co/{repo}/resolve/main/{f['path']}", "m.gguf")
        p = subprocess.Popen([server, "-m", "m.gguf", "-c", "2048", "-t", "4", "--port", "8099", "--jinja",
                              "--reasoning-budget", "0"], stdout=open("server.log", "w"), stderr=subprocess.STDOUT, env=env)
        for _ in range(120):
            try:
                urllib.request.urlopen("http://127.0.0.1:8099/health"); break
            except Exception:
                time.sleep(1)
        for q in ASK:
            body = {"messages": [{"role": "system", "content": SYSTEM}, {"role": "user", "content": q}],
                    "max_tokens": 120, "temperature": 0.3, "repeat_penalty": 1.1}
            r = json.load(urllib.request.urlopen(urllib.request.Request("http://127.0.0.1:8099/v1/chat/completions",
                json.dumps(body).encode(), {"Content-Type": "application/json"}), timeout=300))
            print("Q:", q, "\nA:", r["choices"][0]["message"].get("content", "").replace("\n", " "), flush=True)
        p.kill(); p.wait()
    except Exception as e:
        print("FAILED", repo, e, open("server.log").read()[-1500:] if os.path.exists("server.log") else "")
