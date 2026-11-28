import { useMemo, useState } from 'react';
import { Check, Copy, FileCode2, FolderTree, Terminal } from 'lucide-react';

const javaModules = import.meta.glob('/mhc-pms-java/src/**/*.java', {
  query: '?raw',
  import: 'default',
  eager: true,
}) as Record<string, string>;

interface JavaFileEntry {
  path: string;
  packageName: string;
  fileName: string;
  content: string;
}

export function JavaSourceViewer() {
  const files = useMemo<JavaFileEntry[]>(() => {
    return Object.entries(javaModules)
      .map(([fullPath, content]) => {
        const clean = fullPath.replace('/mhc-pms-java/src/', '');
        const parts = clean.split('/');
        const fileName = parts[parts.length - 1];
        const packageName = parts.slice(0, -1).join('.');
        return {
          path: clean,
          packageName,
          fileName,
          content,
        };
      })
      .sort((a, b) => a.path.localeCompare(b.path));
  }, []);

  const [selectedPath, setSelectedPath] = useState<string>(() =>
    files.find((f) => f.fileName === 'Main.java')?.path ?? files[0]?.path ?? ''
  );
  const [copied, setCopied] = useState(false);

  const selectedFile = files.find((f) => f.path === selectedPath) ?? files[0];

  const grouped = useMemo(() => {
    const map = new Map<string, JavaFileEntry[]>();
    for (const f of files) {
      const list = map.get(f.packageName) ?? [];
      list.push(f);
      map.set(f.packageName, list);
    }
    return Array.from(map.entries());
  }, [files]);

  const handleCopy = async () => {
    if (!selectedFile) return;
    await navigator.clipboard.writeText(selectedFile.content);
    setCopied(true);
    setTimeout(() => setCopied(false), 1800);
  };

  return (
    <div className="max-w-7xl mx-auto p-6 space-y-6">
      <div className="bg-white rounded-2xl border border-slate-200 p-6 shadow-sm flex flex-col md:flex-row md:items-center md:justify-between gap-4">
        <div>
          <div className="inline-flex items-center gap-2 px-3 py-1 rounded-md bg-[#E6F4F7] text-[#007C9D] text-xs font-semibold mb-2">
            <FileCode2 className="w-4 h-4" />
            JDK 17+ • Pure Java Swing • OOP Architecture ({files.length} Source Files)
          </div>
          <h2 className="text-xl font-bold text-slate-800">
            Java Swing Desktop Project Source Code (`mhc-pms-java/src`)
          </h2>
          <p className="text-sm text-slate-600">
            Organized into <code className="font-mono text-[#007C9D]">model</code>,{' '}
            <code className="font-mono text-[#007C9D]">service</code>,{' '}
            <code className="font-mono text-[#007C9D]">util</code>, and{' '}
            <code className="font-mono text-[#007C9D]">ui</code> packages with zero external JAR dependencies.
          </p>
        </div>

        <div className="bg-slate-900 text-slate-100 rounded-xl px-4 py-3 text-xs font-mono space-y-1 shrink-0">
          <div className="flex items-center gap-2 text-[#FDB913] font-semibold">
            <Terminal className="w-3.5 h-3.5" />
            Compile &amp; Run (JDK 17+)
          </div>
          <div>javac -d out $(find mhc-pms-java/src -name &quot;*.java&quot;)</div>
          <div>java -cp out com.mhcpms.Main</div>
        </div>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-12 gap-6">
        {/* Package Tree */}
        <div className="lg:col-span-4 bg-white rounded-2xl border border-slate-200 p-4 shadow-sm max-h-[650px] overflow-y-auto">
          <div className="flex items-center gap-2 text-sm font-bold text-slate-800 pb-3 mb-3 border-b border-slate-100">
            <FolderTree className="w-4 h-4 text-[#007C9D]" />
            Package Structure
          </div>
          <div className="space-y-4">
            {grouped.map(([pkg, entries]) => (
              <div key={pkg}>
                <div className="text-xs font-mono font-semibold text-slate-500 mb-1.5 px-2">
                  {pkg}
                </div>
                <div className="space-y-1">
                  {entries.map((entry) => {
                    const active = entry.path === selectedFile?.path;
                    return (
                      <button
                        key={entry.path}
                        onClick={() => setSelectedPath(entry.path)}
                        className={`w-full text-left px-3 py-2 rounded-lg text-sm font-mono transition ${
                          active
                            ? 'bg-[#007C9D] text-white font-semibold'
                            : 'text-slate-700 hover:bg-[#F4F7F9]'
                        }`}
                      >
                        {entry.fileName}
                      </button>
                    );
                  })}
                </div>
              </div>
            ))}
          </div>
        </div>

        {/* Code Viewer */}
        <div className="lg:col-span-8 bg-slate-950 rounded-2xl border border-slate-800 overflow-hidden shadow-sm flex flex-col max-h-[650px]">
          <div className="bg-slate-900 px-5 py-3 flex items-center justify-between border-b border-slate-800">
            <div className="text-xs font-mono text-slate-300">
              mhc-pms-java/src/{selectedFile?.path}
            </div>
            <button
              onClick={handleCopy}
              className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-lg bg-[#FDB913] text-slate-900 text-xs font-bold hover:bg-[#e5a60b] transition"
            >
              {copied ? <Check className="w-3.5 h-3.5" /> : <Copy className="w-3.5 h-3.5" />}
              {copied ? 'Copied' : 'Copy Class'}
            </button>
          </div>
          <pre className="p-5 text-xs font-mono text-slate-200 overflow-auto leading-relaxed flex-1">
            <code>{selectedFile?.content}</code>
          </pre>
        </div>
      </div>
    </div>
  );
}
