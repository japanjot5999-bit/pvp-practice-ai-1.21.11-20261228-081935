#!/usr/bin/env python3
"""Offline structural validation for the expanded PvP Practice AI project."""
import json, sys
from pathlib import Path
ROOT=Path(__file__).resolve().parents[1]
def fail(msg): print('FAIL:',msg); raise SystemExit(1)
def main():
    metadata=json.loads((ROOT/'src/main/resources/fabric.mod.json').read_text())
    resources=ROOT/'src/main/resources'
    catalogs={name:json.loads((resources/f'{name}.json').read_text()) for name in ['kits','bot_features','arenas','drills','modes','mutators']}
    info=json.loads((ROOT/'PROJECT_INFO.json').read_text())
    if metadata.get('id')!='pvppractice' or metadata.get('depends',{}).get('minecraft')!='~1.21.11': fail('mod metadata mismatch')
    minimums={'kits':416,'bot_features':1024,'arenas':128,'drills':128,'modes':64,'mutators':64}
    for name,minimum in minimums.items():
        rows=catalogs[name]
        if len(rows)<minimum: fail(f'{name} catalog below required count {minimum}')
        if len({r['id'] for r in rows})!=len(rows): fail(f'{name} catalog has duplicate IDs')
        required_text = ['id','group','description'] if name == 'bot_features' else ['id','name']
        if any(any(not r.get(key) for key in required_text) for r in rows): fail(f'{name} catalog has incomplete entries')
    allowed={'aim','movement','attack','defense','tactics','simulation'}
    if {f['group'] for f in catalogs['bot_features']}!=allowed: fail('bot feature groups incomplete')
    if any(not isinstance(f.get('default_enabled'),bool) or f.get('power',0)<=0 or not f.get('description') for f in catalogs['bot_features']): fail('invalid bot feature metadata')
    if any(not a.get('theme') or not a.get('layout') for a in catalogs['arenas']): fail('platform template incomplete')
    java=ROOT/'src/main/java/dev/pvppractice'
    required=['PvPPracticeMod.java','PracticeArenaBuilder.java','BotManager.java','BotSettings.java','BotBrain.java','BotFeatureCatalog.java','KitCatalog.java','KitManager.java','PracticeCatalog.java']
    if any(not (java/x).is_file() for x in required): fail('missing Java source')
    manager=(java/'BotManager.java').read_text(); settings=(java/'BotSettings.java').read_text(); mod=(java/'PvPPracticeMod.java').read_text()
    if 'MAX_BOTS_PER_PLAYER' in manager or 'BotSettings.maySpawn' not in manager: fail('hard-coded bot cap still present')
    if 'maxBotsPerPlayer = 0' not in settings or 'unlimited' not in mod: fail('unlimited bot configuration missing')
    if 'platforms()' not in (java/'PracticeArenaBuilder.java').read_text(): fail('dynamic arena generator missing')
    if not (ROOT/'.github/workflows/build.yml').is_file(): fail('GitHub build workflow missing')
    expected=sum(len(v) for v in catalogs.values())
    if info.get('total_catalog_entries')!=expected: fail('project metadata total mismatch')
    for name, rows in catalogs.items():
        key={'kits':'built_in_kits','bot_features':'bot_feature_modifiers','arenas':'practice_platforms','drills':'training_drills','modes':'session_modes','mutators':'rule_mutators'}[name]
        if info.get(key)!=len(rows): fail(f'PROJECT_INFO count mismatch: {name}')
    print('PvP Practice AI expanded project validation passed')
    print(' | '.join(f'{n}: {len(v)}' for n,v in catalogs.items()))
    print(f'Total catalog entries: {expected}')
if __name__=='__main__':
    try: main()
    except (OSError,json.JSONDecodeError) as e: fail(str(e))
