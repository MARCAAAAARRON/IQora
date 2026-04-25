import os
import glob

# Patterns to include
extensions = ['*.kt', '*.java', '*.xml']
base_dir = r'c:\Users\Marc Arron\AndroidStudioProjects\IQora\app\src\main'

output_file = r'c:\Users\Marc Arron\AndroidStudioProjects\IQora\ALL_SOURCE_CODE.md'

all_files = []

# Collect all files recursively
for root, dirs, files in os.walk(base_dir):
    for file in files:
        if any(file.endswith(ext.replace('*', '')) for ext in extensions):
            # Skip drawable xml files to avoid clutter if they are pure vectors, 
            # but usually they want everything. Let's exclude purely vector xmls or just include all.
            # Usually 'res/layout' and 'res/values' and 'java/' are the most critical.
            all_files.append(os.path.join(root, file))

with open(output_file, 'w', encoding='utf-8') as outfile:
    outfile.write("# Full Source Code Dump\n\n")
    
    for filepath in all_files:
        try:
            with open(filepath, 'r', encoding='utf-8') as infile:
                content = infile.read()
            
            # Determine language for markdown block
            lang = 'xml' if filepath.endswith('.xml') else 'kotlin'
            if filepath.endswith('.java'): lang = 'java'
            
            # Get relative path for readable header
            rel_path = os.path.relpath(filepath, start=r'c:\Users\Marc Arron\AndroidStudioProjects\IQora')
            
            outfile.write(f"## File: `{rel_path}`\n")
            outfile.write(f"```{lang}\n")
            outfile.write(content)
            outfile.write("\n```\n\n")
        except UnicodeDecodeError:
            # Skip binary xmls or weird encodings if any
            pass
            
print(f"Generated {output_file}")
