import { unitFields } from './officeDirectory.js'
import { requireAction } from './planningRules.js'
import { assertScope } from './scopeRules.js'

function assertDepartment(dept, actor, rows) {
  if (!dept) throw new Error('Department no longer exists.')
  assertScope(actor, { departmentId: dept.id }, rows)
  if ((dept.status || 'Active') !== 'Active') throw new Error('Inactive departments are read-only.')
}

export function changeUnit(dept, rows, actorId, command) {
  const actor = requireAction(rows, actorId, 'department.manage')
  assertDepartment(dept, actor, rows)
  const units = dept.units || [], old = units.find(u => u.id === command.id), form = command.form
  if ((old?.revision || 0) !== command.revision) throw new Error('Unit changed. Reopen it and retry.')
  const next = { ...unitFields(dept, rows, command.id, old, form), revision: command.revision + 1 }
  return { ...dept, units: old ? units.map(u => u.id === next.id ? next : u) : [...units, next] }
}

// Preview and commit use identical validation. The caller supplies stable IDs once.
export function applyOfficeImport(dept, rows, actorId, items, ids) {
  if (!Array.isArray(items) || items.length < 1 || items.length > 200 || items.length !== ids.length || new Set(ids).size !== ids.length) throw new Error('Invalid office import batch.')
  return items.reduce((current, form, index) => {
    if ((current.units || []).some(u => u.id === ids[index])) throw new Error('Office import was already applied.')
    return changeUnit(current, rows, actorId, { id: ids[index], revision: 0, form })
  }, dept)
}
