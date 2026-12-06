(function(){
  const form=document.getElementById('need-form');
  const root=document.getElementById('slot-picker');
  const picker=SlotPicker.mount(root,Array.from(form.querySelectorAll('input[name="slot"]')).map(e=>e.value));
  const category=document.getElementById('category'),unit=document.getElementById('unit');
  let goodsUnit=category.value==='VOLUNTEERS'?'':unit.value;
  function updateUnit(){
    if(category.value==='VOLUNTEERS'){if(!unit.readOnly)goodsUnit=unit.value;unit.value='people';unit.readOnly=true;}
    else {if(unit.readOnly)unit.value=goodsUnit;unit.readOnly=false;}
  }
  category.addEventListener('change',updateUnit);updateUnit();
  form.addEventListener('submit',function(e){
    const slots=picker.get();
    if(!slots.length){e.preventDefault();document.getElementById('form-message').textContent='Select at least one delivery time.';return;}
    form.querySelectorAll('input[name="slot"]').forEach(el=>el.remove());
    slots.forEach(value=>{const input=document.createElement('input');input.type='hidden';input.name='slot';input.value=value;form.appendChild(input);});
    document.getElementById('submit-need').disabled=true;
  });
})();