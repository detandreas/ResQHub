(function(){
const form=document.getElementById('filters'), search=document.getElementById('search'), category=document.getElementById('category'), disaster=document.getElementById('disaster');
const cards=Array.from(document.querySelectorAll('#results article'));
function render(){
let count=0;
cards.forEach(card=>{const show=(category.value==='All'||card.dataset.category===category.value)&&(disaster.value==='All'||card.dataset.event===disaster.value)&&card.textContent.toLowerCase().includes(search.value.trim().toLowerCase());card.hidden=!show;if(show)count++;});
document.getElementById('result-count').textContent='Showing '+count+' of '+cards.length+' needs';
document.getElementById('no-results').hidden=count!==0;
}
form.addEventListener('submit',e=>{e.preventDefault();render();});search.addEventListener('input',render);category.addEventListener('change',render);disaster.addEventListener('change',render);render();
})();