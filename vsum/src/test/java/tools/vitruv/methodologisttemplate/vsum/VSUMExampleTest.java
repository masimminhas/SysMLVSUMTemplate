package tools.vitruv.methodologisttemplate.vsum;

import tools.vitruv.framework.vsum.VirtualModelBuilder;
import tools.vitruv.framework.vsum.internal.InternalVirtualModel;
import tools.vitruv.methodologisttemplate.ros.ros.ROSPackage;
import tools.vitruv.methodologisttemplate.raaml.SafetyAnalysis;
import tools.vitruv.methodologisttemplate.raaml.methods.AnalysisMethods;
import tools.vitruv.methodologisttemplate.raaml.SafetyAnalysis; // Ensure this import points to the correct package

import java.nio.file.Path;
import java.util.Collection;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.xmi.impl.XMIResourceFactoryImpl;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

// import mir.reactions.ros2raaml.ros2raamlChangePropagationSpecification; // Removed as it cannot be resolved
import tools.vitruv.change.propagation.ChangePropagationMode;
import tools.vitruv.change.testutils.TestUserInteraction;
import tools.vitruv.framework.views.CommittableView;
import tools.vitruv.framework.views.View;
import tools.vitruv.framework.views.ViewTypeFactory;
import tools.vitruv.framework.vsum.VirtualModel;
import tools.vitruv.methodologisttemplate.raaml.RaamlFactory;

/**
 * This class provides an example how to define and use a VSUM.
 */
public class VSUMExampleTest {

  @BeforeAll
  static void setup() {
    Resource.Factory.Registry.INSTANCE.getExtensionToFactoryMap().put("rosmetamodel", new XMIResourceFactoryImpl());
  }
/*
  @Test
  void systemInsertionAndPropagationTest(@TempDir Path tempDir) {
    VirtualModel vsum = createDefaultVirtualModel(tempDir);
    addSystem(vsum, tempDir);
    // assert that the directly added System is present
    Assertions.assertEquals(1, getDefaultView(vsum, List.of(System.class)).getRootObjects().size());
    // as well as the Root that should be created by the Reactions, see templateReactions.reactions#14
    Assertions.assertEquals(1, getDefaultView(vsum, List.of(SafetyAnalysis.class)).getRootObjects().size());
  }
 
  @Test
  void insertComponent(@TempDir Path tempDir) {
    InternalVirtualModel vsum = createDefaultVirtualModel(tempDir);
    addSystem(vsum, tempDir);
    addComponent(vsum);
    Assertions.assertTrue(assertView(getDefaultView(vsum, List.of(SafetyAnalysis.class, ROSPackage.class)), (View v) -> {
      // assert that a component has been inserted, an entity has been created, and that both have the same name
      return v.getRootObjects(System.class).iterator().next()
        .getClass().getSimpleName().equals("System")
        .equals(v.getRootObjects(SafetyAnalysis.class).iterator().next()
        .getEntities().get(0).getName());
    }));
  }

  @Test
  void renameComponent(@TempDir Path tempDir) {
    final String newName = "newName";
    VirtualModel vsum = createDefaultVirtualModel(tempDir);
    addSystem(vsum, tempDir);
    addComponent(vsum);
    modifyView(getDefaultView(vsum, List.of(System.class)).withChangeDerivingTrait(), (CommittableView v) -> {
      // change the name of the component
      v.getRootObjects(System.class).iterator().next().getComponents().get(0).setName(newName);
    });
    Assertions.assertTrue(assertView(getDefaultView(vsum, List.of(System.class, SafetyAnalysis.class)), (View v) -> {
      // assert that the renaming worked on the component as well as the corresponding entity
      return v.getRootObjects(System.class).iterator().next()
        .getComponents().get(0).getName().equals(newName) 
        && v.getRootObjects(Root.class).iterator().next()
        .getEntities().get(0).getName().equals(newName);
    }));
  }

  @Test
  void deleteComponent(@TempDir Path tempDir) {
    VirtualModel vsum = createDefaultVirtualModel(tempDir);
    addSystem(vsum, tempDir);
    addComponent(vsum);
    modifyView(getDefaultView(vsum, List.of(System.class)).withChangeDerivingTrait(), (CommittableView v) -> {
      v.getRootObjects(System.class).iterator().next().getComponents().remove(0);
    });
    Assertions.assertTrue(assertView(getDefaultView(vsum, List.of(System.class, SafetyAnalysis.class)), (View v) -> {
      // assert that the deletion of the component worked and that the corresponding entity also got deleted
      return v.getRootObjects(System.class).iterator().next().getComponents().isEmpty() 
      && v.getRootObjects(Root.class).iterator().next().getEntities().isEmpty();
    }));
  }
*/
  private void addSystem(VirtualModel vsum, Path projectPath) {
    CommittableView view = getDefaultView(vsum, List.of(System.class)).withChangeDerivingTrait();
    modifyView(view, (CommittableView v) -> {
      v.registerRoot(
          RaamlFactory.eINSTANCE.createSafetyAnalysis(),
          URI.createFileURI(projectPath.toString() + "/example.raaml"));
    });

  }

  private void addComponent(VirtualModel vsum) {
    CommittableView view = getDefaultView(vsum, List.of(System.class)).withChangeDerivingTrait();
    modifyView(view, (CommittableView v) -> {
      var component =(AnalysisMethods)RaamlFactory.eINSTANCE.createSafetyAnalysis();
     // component.setName("specialname");
      v.getRootObjects(SafetyAnalysis.class).iterator().next().getAnalysismethods().add(component);
    });
  }
/* 
  private InternalVirtualModel createDefaultVirtualModel(Path projectPath) {
    InternalVirtualModel model = new VirtualModelBuilder()
        .withStorageFolder(projectPath)
        .withUserInteractorForResultProvider(new TestUserInteraction.ResultProvider(new TestUserInteraction()))
        // Ensure the correct class is used or imported
        .withChangePropagationSpecifications(new tools.vitruv.methodologisttemplate.ros.ros2raamlChangePropagationSpecification())
        .buildAndInitialize();
    model.setChangePropagationMode(ChangePropagationMode.TRANSITIVE_CYCLIC);
    return model;
  }*/

  // See https://github.com/vitruv-tools/Vitruv/issues/717 for more information about the rootTypes
  private View getDefaultView(VirtualModel vsum, Collection<Class<?>> rootTypes) {
    var selector = vsum.createSelector(ViewTypeFactory.createIdentityMappingViewType("default"));
    selector.getSelectableElements().stream()
      .filter(element -> rootTypes.stream().anyMatch(it -> it.isInstance(element)))
      .forEach(it -> selector.setSelected(it, true));
    return selector.createView();
  }

  // These functions are only for convience, as they make the code a bit better readable
  private void modifyView(CommittableView view, Consumer<CommittableView> modificationFunction) {
    modificationFunction.accept(view);
    view.commitChanges();
  }

  private boolean assertView(View view, Function<View, Boolean> viewAssertionFunction) {
    return viewAssertionFunction.apply(view);
  }

}
