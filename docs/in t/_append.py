with open("C:/Users/DOL L-37/Documents/U_hr/project_manager.py", "r", encoding="utf-8") as f: existing = f.read()
addition = open("C:/Users/DOL L-37/Documents/U_hr/_addn.txt", "r", encoding="utf-8").read()
with open("C:/Users/DOL L-37/Documents/U_hr/project_manager.py", "w", encoding="utf-8") as f: f.write(existing + addition)
print("OK", len(existing), len(addition))
