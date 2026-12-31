export function findElement(elementId) {
  return document.getElementById(elementId);
}

export function createElement(tagName, className = '', textContent = '') {
  const element = document.createElement(tagName);
  element.className = className;
  element.textContent = textContent;
  return element;
}

export function showMessage(messageElement, text, isError = true) {
  messageElement.textContent = text;
  messageElement.classList.toggle('success', !isError);
}
