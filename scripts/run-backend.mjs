// Sobe o backend com o Maven Wrapper certo para o sistema operacional.
import { spawn } from 'node:child_process';
import { fileURLToPath } from 'node:url';

// Pasta backend/, resolvida a partir deste arquivo (funciona de qualquer cwd).
const backendDir = fileURLToPath(new URL('../backend/', import.meta.url));

// O caminho relativo explícito (.\ ou ./) é necessário: dentro de scripts npm o
// cmd.exe não procura executáveis na pasta atual. O comando vai como uma única
// string porque arquivos .cmd precisam ser executados pelo shell.
const command =
  process.platform === 'win32'
    ? '.\\mvnw.cmd spring-boot:run'
    : './mvnw spring-boot:run';

spawn(command, { cwd: backendDir, stdio: 'inherit', shell: true }).on(
  'exit',
  (code) => process.exit(code ?? 0),
);
