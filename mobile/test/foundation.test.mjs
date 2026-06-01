import test from 'node:test';
import assert from 'node:assert/strict';
import {existsSync} from 'node:fs';
import {join} from 'node:path';

const root = process.cwd();

test('phase one mobile boundaries exist', () => {
  for (const folder of ['src/api', 'src/screens', 'src/components', 'src/navigation', 'src/types']) {
    assert.equal(existsSync(join(root, folder)), true, `${folder} should exist`);
  }
});
