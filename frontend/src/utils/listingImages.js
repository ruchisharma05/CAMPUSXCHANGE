const imageContext = require.context('../imgs', false, /\.(png|jpe?g|webp|svg)$/i);

const imageCatalog = imageContext.keys().reduce((catalog, key) => {
  const fileName = key.replace('./', '');
  catalog.push({
    fileName,
    src: imageContext(key),
    normalizedFileName: normalizeText(fileName),
  });
  return catalog;
}, []);

const placeholder = imageCatalog.find((image) => image.fileName === 'generic_placeholder.svg') || imageCatalog[0] || { src: '' };

const manualMatches = [
  { match: ['logitech', 'mouse'], fileName: 'logitech_mouse.jpg' },
  { match: ['football'], fileName: 'football.jpg' },
  { match: ['study', 'table'], fileName: 'study_table.jpg' },
  { match: ['cricket', 'kit'], fileName: 'cricket_kit.webp' },
  { match: ['water', 'bottle'], fileName: 'water_bottle.jpg' },
  { match: ['kettle'], fileName: 'kettle.jpg' },
  { match: ['data', 'structures', 'c'], fileName: 'dsa_in_c++.jpg' },
];

function normalizeText(value) {
  return String(value || '')
    .toLowerCase()
    .replace(/&/g, ' and ')
    .replace(/[^a-z0-9]+/g, ' ')
    .replace(/\s+/g, ' ')
    .trim();
}

function tokenize(value) {
  return normalizeText(value).split(' ').filter(Boolean);
}

function getListingSearchText(listing) {
  return [listing?.title, listing?.categoryName, listing?.description, listing?.estimatedValueTag]
    .filter(Boolean)
    .map(normalizeText)
    .join(' ');
}

function scoreCandidate(searchText, candidate) {
  const titleTokens = tokenize(searchText);
  const fileTokens = candidate.normalizedFileName.split(' ').filter(Boolean);
  const exactMatchBonus = searchText === candidate.normalizedFileName ? 50 : 0;
  const tokenOverlap = fileTokens.reduce((score, token) => score + (searchText.includes(token) ? 4 : 0), 0);
  const titleOverlap = titleTokens.reduce((score, token) => score + (candidate.normalizedFileName.includes(token) ? 2 : 0), 0);
  return exactMatchBonus + tokenOverlap + titleOverlap + fileTokens.length;
}

export function resolveListingImage(listing) {
  const searchText = getListingSearchText(listing);
  const searchTokens = tokenize(searchText);

  const manualMatch = manualMatches.find(({ match }) => match.every((token) => searchTokens.includes(token)));
  if (manualMatch) {
    const matched = imageCatalog.find((image) => image.fileName === manualMatch.fileName);
    if (matched) {
      return matched;
    }
  }

  let bestCandidate = null;
  let bestScore = -1;

  imageCatalog.forEach((candidate) => {
    if (candidate.fileName === 'generic_placeholder.svg') {
      return;
    }

    const score = scoreCandidate(searchText, candidate);
    if (score > bestScore) {
      bestCandidate = candidate;
      bestScore = score;
    }
  });

  if (bestCandidate && bestScore >= 6) {
    return bestCandidate;
  }

  return placeholder;
}

export function getImageByFileName(fileName) {
  return imageCatalog.find((image) => image.fileName === fileName) || placeholder;
}

export function getPlaceholderImage() {
  return placeholder;
}