/* Máscaras e validação de telefone e CNH. Sem dependências: serve para qualquer página.
   A máscara só ajuda quem digita. A proteção de verdade é a validação (aqui E na API). */
(function () {
  'use strict';
  var DDDS = ('11 12 13 14 15 16 17 18 19 21 22 24 27 28 31 32 33 34 35 37 38 41 42 43 44 45 46 47 48 49 ' +
    '51 53 54 55 61 62 63 64 65 66 67 68 69 71 73 74 75 77 79 81 82 83 84 85 86 87 88 89 91 92 93 94 95 96 97 98 99').split(' ');

  var digitos = function (v) { return String(v == null ? '' : v).replace(/\D/g, ''); };

  /* (17) 99123-4567  ou  (17) 3456-7890 */
  function telefone(v) {
    var d = digitos(v).slice(0, 11);
    if (!d) return '';
    if (d.length <= 2) return '(' + d;
    if (d.length <= 6) return '(' + d.slice(0, 2) + ') ' + d.slice(2);
    if (d.length <= 10) return '(' + d.slice(0, 2) + ') ' + d.slice(2, 6) + '-' + d.slice(6);
    return '(' + d.slice(0, 2) + ') ' + d.slice(2, 7) + '-' + d.slice(7);
  }

  /* 123456789-01  (os 2 últimos dígitos são os verificadores) */
  function cnh(v) {
    var d = digitos(v).slice(0, 11);
    return d.length > 9 ? d.slice(0, 9) + '-' + d.slice(9) : d;
  }

  /* Devolve '' quando está válido, ou a mensagem do problema. Vazio é válido (quem exige é o "required"). */
  function validarTelefone(v) {
    var d = digitos(v);
    if (!d) return '';
    if (d.length !== 10 && d.length !== 11) return 'Informe o DDD e o número (10 ou 11 dígitos).';
    if (DDDS.indexOf(d.slice(0, 2)) < 0) return 'DDD inválido.';
    if (d.length === 11 && d.charAt(2) !== '9') return 'Celular com 11 dígitos deve começar com 9 depois do DDD.';
    if (d.length === 10 && !/[2-5]/.test(d.charAt(2))) return 'Telefone fixo deve começar com 2, 3, 4 ou 5 depois do DDD.';
    if (/^(\d)\1+$/.test(d.slice(2))) return 'Número inválido.';
    return '';
  }

  function validarCnh(v) {
    var d = digitos(v);
    if (!d) return '';
    if (d.length !== 11) return 'A CNH tem 11 dígitos.';
    if (/^(\d)\1{10}$/.test(d)) return 'CNH inválida.';
    var n = d.split('').map(Number), soma = 0, i;
    for (i = 0; i < 9; i++) soma += n[i] * (9 - i);
    var dv1 = soma % 11, desc = 0; if (dv1 >= 10) { dv1 = 0; desc = 2; }
    soma = 0; for (i = 0; i < 9; i++) soma += n[i] * (i + 1);
    var dv2 = (soma % 11) - desc; if (dv2 < 0) dv2 += 11; if (dv2 >= 10) dv2 = 0;
    return dv1 === n[9] && dv2 === n[10] ? '' : 'CNH inválida: confira os números.';
  }

  /* Liga a máscara e a validação a um <input>. tipo: 'telefone' ou 'cnh'. */
  function aplicar(input, tipo) {
    var ehCnh = tipo === 'cnh', mascara = ehCnh ? cnh : telefone, validar = ehCnh ? validarCnh : validarTelefone;
    input.setAttribute('inputmode', 'numeric');
    input.setAttribute('autocomplete', ehCnh ? 'off' : 'tel');
    input.setAttribute('maxlength', ehCnh ? '12' : '15');
    var atualizar = function () { input.value = mascara(input.value); input.setCustomValidity(validar(input.value)); };
    input.addEventListener('input', atualizar);
    atualizar();
    return input;
  }

  window.BPMascaras = { digitos: digitos, telefone: telefone, cnh: cnh, validarTelefone: validarTelefone, validarCnh: validarCnh, aplicar: aplicar };
})();
