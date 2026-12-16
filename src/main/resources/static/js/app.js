document.addEventListener('DOMContentLoaded',()=>{
 document.querySelectorAll('[data-confirm]').forEach(form=>form.addEventListener('submit',event=>{if(!confirm(form.dataset.confirm))event.preventDefault()}));
 const toggle=document.querySelector('.menu-toggle');const nav=document.querySelector('#main-nav');
 if(toggle&&nav)toggle.addEventListener('click',()=>{const expanded=toggle.getAttribute('aria-expanded')==='true';toggle.setAttribute('aria-expanded',String(!expanded));nav.classList.toggle('is-open',!expanded)});
 const role=document.querySelector('#role-select');const doctorField=document.querySelector('#doctor-field');const nurseField=document.querySelector('#nurse-field');
 if(role&&doctorField&&nurseField){const doctor=doctorField.querySelector('select');const nurse=nurseField.querySelector('select');const update=()=>{doctorField.hidden=role.value!=='MEDECIN';nurseField.hidden=role.value!=='INFIRMIER';doctor.disabled=role.value!=='MEDECIN';nurse.disabled=role.value!=='INFIRMIER';doctor.required=role.value==='MEDECIN';nurse.required=role.value==='INFIRMIER'};role.addEventListener('change',()=>{doctor.value='';nurse.value='';update()});update()}
 const search=document.querySelector('#user-search');const roleFilter=document.querySelector('#user-role-filter');const rows=[...document.querySelectorAll('[data-user-row]')];const noResults=document.querySelector('#user-no-results');
 if(search&&roleFilter&&rows.length){const filter=()=>{const query=search.value.trim().toLocaleLowerCase('fr');const selectedRole=roleFilter.value;let visible=0;rows.forEach(row=>{const matchesText=row.textContent.toLocaleLowerCase('fr').includes(query);const matchesRole=!selectedRole||row.dataset.userRole===selectedRole;row.hidden=!(matchesText&&matchesRole);if(!row.hidden)visible++});if(noResults)noResults.hidden=visible!==0};search.addEventListener('input',filter);roleFilter.addEventListener('change',filter)}
 const normalizeText=value=>value.normalize('NFD').replace(/\p{Diacritic}/gu,'').toLocaleLowerCase('fr');
 const readCellText=cell=>{const copy=cell.cloneNode(true);copy.querySelectorAll('form,button,select,input,textarea').forEach(control=>control.remove());return copy.textContent.trim()};
 document.querySelectorAll('table').forEach((table,index)=>{
  const body=table.tBodies[0];
  if(!body||table.querySelector('[data-user-row]')||table.querySelector('tbody input[name="nomMedicament"],tbody input[name="posologie"],tbody input[name="duree"],tbody input[name="instructions"]'))return;
  const headers=[...table.querySelectorAll('thead th')];
  const rows=[...body.rows].filter(row=>row.cells.length===headers.length);
  if(!headers.length||!rows.length)return;
  const toolbar=document.createElement('div');toolbar.className='table-filters table-tools';
  const searchLabel=document.createElement('label');searchLabel.className='sr-only';searchLabel.htmlFor=`table-search-${index}`;searchLabel.textContent='Rechercher dans ce tableau';
  const tableSearch=document.createElement('input');tableSearch.id=`table-search-${index}`;tableSearch.type='search';tableSearch.className='table-search';tableSearch.placeholder='Rechercher dans le tableau…';tableSearch.setAttribute('aria-label','Rechercher dans ce tableau');
  toolbar.append(searchLabel,tableSearch);
  const columnFilters=[];
  headers.forEach((header,column)=>{
   const heading=header.textContent.trim();
   if(!heading||/action/i.test(heading))return;
   const values=[...new Set(rows.map(row=>readCellText(row.cells[column])).filter(Boolean))];
   if(values.length<2||values.length>8)return;
   const filter=document.createElement('select');filter.className='table-filter';filter.setAttribute('aria-label',`Filtrer par ${heading}`);
   const all=document.createElement('option');all.value='';all.textContent=`Tous — ${heading}`;filter.append(all);
   values.sort((a,b)=>a.localeCompare(b,'fr')).forEach(value=>{const option=document.createElement('option');option.value=value;option.textContent=value;filter.append(option)});
   toolbar.append(filter);columnFilters.push({column,filter});
  });
  const tableContainer=table.closest('.table-responsive')||table;
  tableContainer.parentNode.insertBefore(toolbar,tableContainer);
  const emptyRow=document.createElement('tr');emptyRow.hidden=true;emptyRow.className='table-no-results';
  const emptyCell=document.createElement('td');emptyCell.colSpan=headers.length;emptyCell.textContent='Aucun résultat ne correspond à votre recherche.';emptyCell.className='text-center text-secondary py-4';emptyRow.append(emptyCell);body.append(emptyRow);
  const applyFilters=()=>{
   const query=normalizeText(tableSearch.value.trim());let visible=0;
   rows.forEach(row=>{
    const matchesQuery=!query||normalizeText([...row.cells].map(readCellText).join(' ')).includes(query);
    const matchesColumns=columnFilters.every(({column,filter})=>!filter.value||normalizeText(readCellText(row.cells[column]))===normalizeText(filter.value));
    row.hidden=!(matchesQuery&&matchesColumns);if(!row.hidden)visible++;
   });
   emptyRow.hidden=visible>0;
  };
  tableSearch.addEventListener('input',applyFilters);columnFilters.forEach(({filter})=>filter.addEventListener('change',applyFilters));
 });
});
