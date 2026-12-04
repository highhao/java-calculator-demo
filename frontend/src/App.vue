<script setup>
import { computed, onMounted, onUnmounted, ref } from 'vue';
import { message } from './locale.js';

const calculator = ref(null);
const input = ref('');
const pending = ref(null);
const busy = ref(false);
const error = ref('');
const symbols = { ADD: '+', SUBTRACT: '−', MULTIPLY: '×', DIVIDE: '÷' };
const display = computed(() => input.value || calculator.value?.value || '0');
const expression = computed(() => pending.value ? `${calculator.value?.value ?? '0'} ${symbols[pending.value]}` : '目前結果');

async function request(path, body) {
  busy.value = true;
  error.value = '';
  try {
    const response = await fetch(path, {
      method: 'POST',
      headers: body ? { 'Content-Type': 'application/json' } : {},
      body: body ? JSON.stringify(body) : undefined
    }).catch(() => { throw new Error(message('無法連線至後端', 'Unable to connect to the server')); });
    const result = await response.json();
    if (!response.ok || !result.success) throw new Error(result.error || message('操作失敗', 'Operation failed'));
    calculator.value = result.data;
    return true;
  } catch (exception) {
    error.value = exception.message || message('無法連線至後端', 'Unable to connect to the server');
    return false;
  } finally {
    busy.value = false;
  }
}

function digit(value) {
  if (busy.value || !calculator.value) return;
  error.value = '';
  if (value === '.' && input.value.includes('.')) return;
  if (value === '.') input.value = input.value ? `${input.value}.` : '0.';
  else if (input.value === '0') input.value = value;
  else input.value += value;
}

async function commit() {
  if (!input.value) return true;
  const operand = input.value.endsWith('.') ? input.value.slice(0, -1) : input.value;
  const operation = pending.value || 'ADD';
  const ok = await request(`/calculators/${calculator.value.id}/calculate`, { operation, operand });
  if (ok) input.value = '';
  return ok;
}

async function chooseOperation(operation) {
  if (busy.value || !calculator.value) return;
  if (await commit()) pending.value = operation;
}

async function equals() {
  if (busy.value || !calculator.value || !input.value) return;
  if (await commit()) pending.value = null;
}

async function history(action) {
  if (busy.value || !calculator.value) return;
  if (await request(`/calculators/${calculator.value.id}/${action}`)) {
    input.value = '';
    pending.value = null;
  }
}

function toggleSign() {
  if (!input.value) input.value = '-0';
  else input.value = input.value.startsWith('-') ? input.value.slice(1) : `-${input.value}`;
}

function onKeydown(event) {
  if (event.ctrlKey || event.metaKey || event.altKey || event.repeat) return;
  if (event.target instanceof HTMLElement && event.target.tagName === 'BUTTON' && (event.key === 'Enter' || event.key === ' ')) return;
  if (/^[0-9.]$/.test(event.key)) { event.preventDefault(); digit(event.key); }
  else if (['+', '-', '*', '/'].includes(event.key)) {
    event.preventDefault();
    chooseOperation({ '+': 'ADD', '-': 'SUBTRACT', '*': 'MULTIPLY', '/': 'DIVIDE' }[event.key]);
  } else if (event.key === 'Enter' || event.key === '=') { event.preventDefault(); equals(); }
  else if (event.key === 'Backspace') { event.preventDefault(); input.value = input.value.slice(0, -1); }
  else if (event.key === 'Escape') { event.preventDefault(); history('clear'); }
}

onMounted(() => { window.addEventListener('keydown', onKeydown); request('/calculators'); });
onUnmounted(() => window.removeEventListener('keydown', onKeydown));
</script>

<template>
  <main class="page">
    <section class="calculator" aria-label="計算機">
      <header><div><p class="eyebrow">STANDARD CALCULATOR</p><h1>計算機</h1></div><span class="badge">標準</span></header>
      <div class="screen" aria-live="polite"><p class="expression">{{ expression }}</p><output>{{ display }}</output></div>
      <p class="status" role="status">{{ error || (busy ? '運算中…' : '輸入數字後選擇運算符號') }}</p>
      <div class="history">
        <button type="button" :disabled="busy || !calculator || calculator.undoCount === 0" @click="history('undo')">↶ <span>Undo</span></button>
        <button type="button" :disabled="busy || !calculator || calculator.redoCount === 0" @click="history('redo')">↷ <span>Redo</span></button>
        <button type="button" :disabled="busy || !calculator" @click="history('clear')">清除</button>
      </div>
      <div class="keys">
        <button class="utility" :disabled="busy || !calculator" @click="input = input.slice(0, -1)" aria-label="刪除最後一位">⌫</button>
        <button class="utility" :disabled="busy || !calculator" @click="toggleSign" aria-label="切換正負號">±</button>
        <button class="utility" :disabled="busy || !calculator" @click="input = ''">CE</button>
        <button class="operator" :class="{ selected: pending === 'DIVIDE' }" :disabled="busy || !calculator" @click="chooseOperation('DIVIDE')">÷</button>
        <template v-for="row in [['7','8','9','MULTIPLY'], ['4','5','6','SUBTRACT'], ['1','2','3','ADD']]" :key="row[0]">
          <button v-for="value in row.slice(0, 3)" :key="value" :disabled="busy || !calculator" @click="digit(value)">{{ value }}</button>
          <button class="operator" :class="{ selected: pending === row[3] }" :disabled="busy || !calculator" @click="chooseOperation(row[3])">{{ symbols[row[3]] }}</button>
        </template>
        <button class="zero" :disabled="busy || !calculator" @click="digit('0')">0</button>
        <button :disabled="busy || !calculator" @click="digit('.')">.</button>
        <button class="equals" :disabled="busy || !calculator" @click="equals">=</button>
      </div>
      <p class="hint">鍵盤：數字、+ − * /、Enter、Backspace、Esc 清除</p>
    </section>
  </main>
</template>

<style>
:root { font-family: Inter, system-ui, -apple-system, sans-serif; color: #edf3fc; background: #161d2d; }
* { box-sizing: border-box; }
body { margin: 0; }
.page { min-height: 100dvh; display: grid; place-items: center; padding: 24px 16px; background: radial-gradient(ellipse at 50% 0%, #34445e 0%, #1d273a 45%, #161d2d 100%); }
.calculator { width: min(100%, 400px); padding: 28px; background: #202a3d; border: 1px solid #39465d; border-radius: 24px; box-shadow: 0 28px 80px #0a101db3; }
header { display: flex; align-items: center; justify-content: space-between; margin-bottom: 25px; }
.eyebrow { color: #91a3bd; font-size: .65rem; letter-spacing: .15em; font-weight: 700; margin: 0 0 6px; }
h1 { margin: 0; font-size: 1.3rem; letter-spacing: .02em; }.badge { color: #b7cae4; border: 1px solid #53647d; padding: 6px 11px; border-radius: 99px; font-size: .75rem; }
.screen { background: #151e2d; border: 1px solid #34435a; border-radius: 15px; padding: 18px 20px; text-align: right; min-height: 116px; }
.expression { color: #95a8c3; min-height: 1.2em; margin: 0 0 10px; font-size: .85rem; }
output { display: block; font-size: clamp(2rem, 9vw, 2.8rem); font-weight: 600; line-height: 1.15; overflow-wrap: anywhere; }
.status { min-height: 1.3em; color: #a6b8ce; font-size: .78rem; margin: 11px 2px 14px; overflow-wrap: anywhere; }
.history, .keys { display: grid; gap: 10px; }.history { grid-template-columns: repeat(3, 1fr); margin-bottom: 14px; }.keys { grid-template-columns: repeat(4, 1fr); }
button { font: inherit; border: 1px solid #566780; border-radius: 10px; min-height: 58px; background: #394a63; color: #fff; font-size: 1.22rem; font-weight: 600; cursor: pointer; touch-action: manipulation; box-shadow: 0 3px 0 #172131; }
button:hover:not(:disabled) { background: #4b607c; }button:focus-visible { outline: 3px solid #91c8ff; outline-offset: 2px; }button:disabled { opacity: .38; cursor: default; }
.history button { min-height: 40px; font-size: .82rem; background: #2b3a50; box-shadow: none; }.utility { color: #d2def0; background: #304159; }.operator { color: #dcecff; background: #445e7f; }.operator.selected { outline: 2px solid #a8ceff; }.equals { background: #df795f; border-color: #eea08b; color: #1d2430; box-shadow: 0 3px 0 #a74c3b; }.equals:hover:not(:disabled) { background: #ee9279; }.zero { grid-column: span 2; }
.hint { color: #9aadc4; font-size: .72rem; text-align: center; margin: 18px 0 0; line-height: 1.6; }
@media (max-width: 400px) { .page { padding: 12px; }.calculator { padding: 20px; border-radius: 18px; }button { min-height: 52px; } }
</style>
