package controller;

import java.awt.Color;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JComponent;

import controller.Selector.SELECTABLE;
import model.Buildings;
import model.CityMap;
import model.TraficManager;
import model.Intersection;
import model.Path;
import model.Residences;
import model.Road;
import model.School;
import model.Selectable;
import model.TrafficLight;
import model.Vehicules.Vehicles;
import view.IntersectionView;
import view.RoadView;

public class SelectorEditor {
	private CityMap city; // The city map being managed
	private boolean canSelect = true; // Flag to allow selection
	private boolean isSelected = false; // Indicates if an item is selected

	private SELECTABLE typeSelected; // Type of the currently selected item

	private Selectable selectedItem; // selected item

	private boolean editorMode = false;
	private SELECTABLE editorType;
	private boolean editorAdd = true;
	private boolean editorSelect = true;
	private boolean editorDelete = false;

	private static SelectorEditor INSTANCE;// Use the same SelectorEditor for all the mapeditor

	// Constructor for the Selector class
	public SelectorEditor(CityMap city) {
		this.city = city; // Initialize the city map
	}

	public static SelectorEditor getInstance() {
        if (INSTANCE == null) {
            throw new IllegalStateException("SelectorEditor null");
        }
        return INSTANCE;
    }

	public static void setInstance(SelectorEditor editor) {
        INSTANCE = editor;
    }


	// Creates a mouse listener for a given component
	public MouseAdapter createMouseListener(JComponent component) {
		return new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) { // Handle mouse clicks
				System.out.println("mouse clicked");
				if (!canSelect)
					return; // Exit if selection is not allowed

				if (editorMode) {
					if (component instanceof RoadView) { // Handle RoadView
						RoadView roadView = (RoadView) component;
						Selectable roadModel = roadView.getRoad();

						if (editorSelect) {
							System.out.println("editor select");
							handleSelectable(roadModel, SELECTABLE.ROAD);
						} else if (editorAdd) {
							if (editorType == SELECTABLE.INTERSECTION) {

							} else if (editorType == SELECTABLE.ROAD) {

							}
						} else if (editorDelete) {
							city.getRoads().remove(roadView.getRoad());
						}
					} else if (component instanceof IntersectionView) { // Handle IntersectionView
						IntersectionView intersectionView = (IntersectionView) component;
						Selectable intersectionModel = intersectionView.getIntersection();
						if (editorSelect) {
							handleSelectable(intersectionModel, SELECTABLE.INTERSECTION);
						} else if (editorAdd) {
							if (editorType == SELECTABLE.TRAFFICLIGHT) {
								TrafficLight trafficLight = new TrafficLight();
								//intersectionView.getIntersection() // Add the trafficLight to the intersection.

							} else if (editorType == SELECTABLE.ROAD) {
								if (intersectionView.getIntersection().getId() != ((Intersection) selectedItem).getId()
										&& (intersectionView.getIntersection().getX() == ((Intersection) selectedItem)
												.getX()
												|| intersectionView.getIntersection()
														.getY() == ((Intersection) selectedItem).getY())){
															Road road = new Road(1, "road1", (Intersection) selectedItem, intersectionView.getIntersection(), 130, 1, null);
															city.getRoads().add(road);
														}
							}
						} else if (editorDelete) {
							city.getIntersections().remove(intersectionView.getIntersection());
						}
					}
					/*
					 * else if (component instanceof TrafficLightView) { // Uncomment if
					 * TrafficLightView is implemented
					 * TrafficLightView trafficLightView = (TrafficLightView) component;
					 * Selectable trafficLightModel = trafficLightView.getTrafficLight();
					 * handleSelectable(vehicleModel, SELECTABLE.TRAFFICLIGHT);
					 * }
					 */
					else {
						// deselect(); // Deselect if not a selectable component
						if (editorAdd) {
							if (editorType == SELECTABLE.INTERSECTION) {
								Intersection intersection = new Intersection(1, "intersction1", e.getX(), e.getY());
								city.getIntersections().add(intersection);
							} else if (editorType == SELECTABLE.ROAD) {

							}

						}
					}
				}
			}
		};
	}

	public void delete(Selectable selectable, SELECTABLE type) {
		if (selectedItem == null){
			System.out.println("nothing to delete");
			return;
		}
		switch (type) {
			case INTERSECTION:
				Intersection intersectionToRemove = (Intersection) selectedItem;
            	city.getIntersections().remove(intersectionToRemove);
            	System.out.println("Intersection deleted");
            	break;
			case ROAD :
				Road roadToRemove = (Road) selectedItem;
            	city.getRoads().remove(roadToRemove);
            	System.out.println("Road deleted : ID " + roadToRemove.getId());
            	break;
			case BUILDING:
				Buildings b = (Buildings) selectedItem;
				boolean removed = false;
				// pour chaque ensemble de residences
				for (Residences res : city.getResidences()) {
					// si cette residence contient notre building, on le supprime
					if (res.getBuildings().remove(b)) {
						System.out.println("Building deleted");
						removed = true;
						break;
					}
				}
				if (!removed) {
					System.out.println("Building not found in any residence");
				}
				break;
			default:
				System.out.println("No type");
				break;
		}
	}

	// Deselects all selected items
	public void deselect() {
		selectedItem = null; // Clear the list of selected items
		typeSelected = null; // Reset selected type
		isSelected = false; // Reset selection flag
	}

	// Handles the selection of a selectable item
	public void handleSelectable(Selectable selectable, SELECTABLE type) {
		if (selectable == null)
			return; // Exit if null
		selectedItem = selectable; // Add to selected items
		isSelected = true; // Set selection flag
		typeSelected = type; // Set type of selected item
	}

	public void addItem(int x, int y) {
		if (editorType == null)
			return;
		switch (editorType) {
			case INTERSECTION:
				Intersection newIntersection = new Intersection(
					city.getIntersections().size() + 1,
					"Intersection " + (city.getIntersections().size() + 1),
					x, y
				);
				city.addIntersection(newIntersection);
				System.out.println("added at" + x + ", " + y + ")");
				break;
			case ROAD :
				if (!(selectedItem instanceof Intersection)) {
					System.out.println("select an intersection first");
					return;
				}	

				Intersection startIntersection = (Intersection) selectedItem;

				// End intersection
				Intersection endIntersection = new Intersection(
					city.getIntersections().size() + 1,
					"Intersection " + (city.getIntersections().size() + 1),
					x, y
				);
				city.addIntersection(endIntersection);

				// Create road between intersections
				Road newRoad = new Road(
					city.getRoads().size() + 1,
					"Road " + (city.getRoads().size() + 1),
					startIntersection,
					endIntersection,
					50,  // max speed
					2,   // number of lanes
				null // no traffic light
				);
				city.addRoad(newRoad);

				System.out.println("new road added between " + startIntersection.getName() + " and " + endIntersection.getName());
				break;
			case BUILDING:
   					Buildings newBuilding = new School (0, 100, 100, x);

    				boolean placed = false;
    			for (Residences block : city.getResidences()) {
        			if (block.getFreeArea().contains(x, y)) {
            			block.getBuildings().add(newBuilding);
            			System.out.println("Building added at (" + x + ", " + y + ") into existing residence");
            			placed = true;
            			break;
        			}	
    			}
    			break;


			default:
				break;
		}
	}

	public boolean isSelected() {
		return isSelected;
	}

	public Selectable getSelectedItem() {
		return selectedItem;
	}

	public SELECTABLE getTypeSelected() {
		return typeSelected;
	}

	public void toggleEditorMode() {
		editorMode = !editorMode;
	}
	
	public boolean getEditorMode() {
		return editorMode;
	}

	public void setEditorType(SELECTABLE editorType) {
		this.editorType = editorType;
	}

	public CityMap getCity() {
		return city;
	}

	public void setCity(CityMap city) {
		this.city = city;
	}

	public void setEditorMode(boolean editorMode) {
		this.editorMode = editorMode;
	}


}
