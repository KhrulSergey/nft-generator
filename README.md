# NFT Generator of images and meta for Metaplex Tokensale 

### Project Description: NFT-Generator
#### 1. **Technology Stack**
The _NFT-Generator_ project is built using the following technology stack:
- **Backend Framework:** Spring Boot (v2.5.4), Java 11, PostgreSQL database, Java Faker
    - Spring Data JPA: ORM for interacting with a PostgreSQL database.
    - Spring Security: To manage authentication and security features.
    - Spring MVC: Handles web requests for NFT generation and metadata API endpoints.

#### 2. **How to Write Metadata Files for NFT Generation**
The NFT-Generator uses JSON files to define the structure of collections and assets for generating NFT metadata. Below are guidelines to create the required files:

##### **a) Collection Metadata File (e.g., )`Dropchichi_Collection.json`**
This file contains details about the entire collection of NFTs and specifies basic properties and configuration. Here's how to structure it:
1. **High-Level Collection Properties:**
    - `name`: The name of the collection (e.g., ). `"Dropchichi"`
    - `familyName`: A larger category or universe the collection belongs to `"Dropchichi Universe"`
    - `description`: An optional description of the collection.

2. **Holder Information:**

3. **Collection Properties:**
    - : Path to assets used for NFT generation (e.g., ). `./assets/DropchichiAssets`
    - : File extension for asset images (e.g., ). `png`
    - : Maximum number of NFTs in this collection. `collectionSizeLimit`
    - : Flag to indicate if all assets should be used. `useAllAssetsWithGenerating`
    - : Base name for the generated NFTs. `outputResourceBaseName`
    - : Specifies the width and height (e.g., , ). `"width": 800, "height": 800`
    - : Path for storing final NFT images. `outputResourcePath`

4. **Skin Types and Categories:**
    - : Array of different skin types or characters `"Man", "Viking", "Alien omicronian"`
    - : Categories for rarity `uniquenessCategoryList,"common","rare","relict"`

##### **b) Asset Metadata File (e.g., )`Dropchichi_Assets.json`**
This file defines individual assets (e.g., heads, backgrounds, shirts) used to generate NFTs. Each asset is represented as a JSON object.
1. **Main Properties of a Single Asset:**
    - `fileName`: The name of the file in the assets folder `"default"`
    - `name`: Human-readable name of the asset `"Main back"`
    - `category`: Defines the type `"Background","Body","Eyes"`
    - `color`: Optional color description for the asset `"rainbow","white"`
    - `isDefault`: Indicates whether this is the default asset for its category (e.g., `true`).
    - `uniqueness`: The rarity of the asset `"common","rare","relict"`

2. **Extended Properties:**
    - `skinType`: Specifies if the asset is limited to certain character types `"Alien omicronian"`
    - `skinColor`: Color of the skin for applicable categories, such as `"green","ginger"`
    - `layerPriority`: Specifies the rendering order for asset layers (e.g., `2` for , `10` for `Mouth`). `Background`

3. **Example Categories:**
    - **Background**: Defines the visual backdrop for an NFT.
    - **Weapon**: Adds weapons such as axes or blasters.
    - **Legs, Body, Head**: Defines various structural components.
    - **Shirt**: Adds clothing for the NFT.
    - **Eyes, Mouth**: Facial features.
    - **Body deco, Head deco**: Accessories or decorations.

#### 3. Workflow for Creating Metadata
1. Write the collection file (`Collection.json`) to set up high-level configurations and constraints.
2. Create detailed asset definitions in the `Assets.json` file.
3. Store image files for each asset in the folder with appropriate naming as defined in `fileName, assetsPath`

By following these conventions, the generator can combine assets, apply rarity distributions, and output the NFT collection along with metadata files.


### 4. Generating and Retrieving Information about NFT Collections

| **Aspect** | **Controller** | **Endpoint** | **Purpose** |
| --- | --- | --- | --- |
| Load Metadata | NftGeneratingController | `/api/staff/load_collection` | Loads metadata from JSON for a collection. |
| Generate Resources | NftGeneratingController | `/api/staff/generate` | Generates NFT resources based on metadata. |
| Retrieve Collection Info | NftCollectionController | `/api/collection/` | Fetches full collection metadata. |
| Fetch Filters | NftCollectionController | `/api/collection/filters` | Retrieves asset-related filters in a collection. |
| Fetch Resources | NftCollectionController | `/api/collection/resources` | Retrieves a list/page of generated NFT resources. |
| Calculate Rarity | NftGeneratingController | `/api/staff/calculate` | Calculates rarity for the collection's assets. |
| Normalize Rarity | NftGeneratingController | `/api/staff/normalize` | Normalizes rarity across the collection's assets. |
| Render Resources | NftGeneratingController | `/api/staff/render` | Renders visual NFT resources. |
