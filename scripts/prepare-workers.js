const fs = require('fs');
const path = require('path');
const vm = require('vm');
const root = path.resolve(__dirname, '..');
const dest = path.join(root, 'public', 'workers');
fs.mkdirSync(dest, { recursive: true });
for (const name of ['mapCanvas', 'nbt']) {
  const source = fs.readFileSync(path.join(root, 'src', 'components', 'mapart', 'workers', name + '.jsworker'), 'utf8');
  new vm.Script(source);
  fs.writeFileSync(path.join(dest, name + '.js'), source);
}
