// Shared Office / Unit resolution, cascading dropdown options, and filter matching
// used consistently across Planning, Templates, Audits, Reports, Findings, Compliance,
// Periodic Returns, and Documents.

export function departmentUnits(departments = [], departmentId = '', includeInactive = false) {
  if (!departmentId || departmentId === 'all') return []
  const dept = (departments || []).find((d) => d.id === departmentId)
  if (!dept) return []
  return (dept.units || []).filter((u) => includeInactive || (u.status || 'Active') === 'Active')
}

export function allDepartmentUnits(departments = [], departmentId = 'all', includeInactive = false) {
  const depts =
    departmentId && departmentId !== 'all'
      ? (departments || []).filter((d) => d.id === departmentId)
      : departments || []
  return depts.flatMap((d) =>
    (d.units || [])
      .filter((u) => includeInactive || (u.status || 'Active') === 'Active')
      .map((u) => ({
        ...u,
        departmentId: d.id,
        departmentName: d.name,
        departmentCode: d.code || d.name
      }))
  )
}

export function unitBelongsToDept(departments = [], departmentId = 'all', unitId = 'all') {
  if (!unitId || unitId === 'all' || unitId === '__dept_wide') return true
  if (!departmentId || departmentId === 'all') return true
  const dept = (departments || []).find((d) => d.id === departmentId)
  return !!dept && (dept.units || []).some((u) => u.id === unitId)
}

export function resolveUnitName(departments = [], departmentId = '', unitId = '', fallback = '') {
  if (fallback) return fallback
  if (!unitId) return ''
  const dept = (departments || []).find((d) => d.id === departmentId)
  const hit = dept
    ? (dept.units || []).find((u) => u.id === unitId)
    : (departments || []).flatMap((d) => d.units || []).find((u) => u.id === unitId)
  return hit?.name || ''
}

export function recordUnitId(record, audits = []) {
  if (!record) return ''
  if (record.unitId) return record.unitId
  if (record.auditId) {
    const a = (audits || []).find((x) => x.id === record.auditId)
    if (a?.unitId) return a.unitId
  }
  return ''
}

export function recordUnitName(record, departments = [], audits = []) {
  if (!record) return ''
  const uid = recordUnitId(record, audits)
  const fallback =
    record.unitName ||
    record.officeName ||
    (record.auditId ? (audits || []).find((x) => x.id === record.auditId)?.unitName || '' : '')
  return resolveUnitName(departments, record.departmentId, uid, fallback)
}

export function buildUnitFilterOptions(departments = [], departmentId = 'all') {
  const scoped = departmentId && departmentId !== 'all'
  const units = allDepartmentUnits(departments, departmentId, false)
  return [
    { value: 'all', label: 'All units / offices' },
    { value: '__dept_wide', label: 'Department-wide' },
    ...units.map((u) => ({
      value: u.id,
      label: scoped
        ? u.name + (u.district ? ` · ${u.district}` : '')
        : `${u.name} (${u.departmentCode})`
    }))
  ]
}

export function matchesUnitFilter(unitIdValue, filterValue) {
  if (!filterValue || filterValue === 'all') return true
  if (filterValue === '__dept_wide') return !unitIdValue
  return unitIdValue === filterValue
}
